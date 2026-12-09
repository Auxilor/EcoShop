package com.willfp.ecoshop.sellchests.service

import com.willfp.ecoshop.api.sell.SellSource
import com.willfp.ecoshop.core.lifecycle.Tickable
import com.willfp.ecoshop.core.world.liveState
import com.willfp.ecoshop.sellchests.model.IndexedChest
import com.willfp.ecoshop.sellchests.model.OfflineEligibility
import com.willfp.ecoshop.sellchests.model.Overflow
import com.willfp.ecoshop.sellchests.ui.SellChestHolograms
import com.willfp.ecoshop.selling.service.InventoryTarget
import com.willfp.ecoshop.selling.service.SellRequest
import com.willfp.ecoshop.selling.service.SellResult
import com.willfp.ecoshop.selling.service.SellService
import com.willfp.ecoshop.selling.service.Seller
import com.willfp.ecoshop.selling.ui.SellMessages
import org.bukkit.Bukkit
import org.bukkit.block.Container
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.entity.player.asAudience
import wiki.ecohub.game.world.isReachable
import wiki.ecohub.ui.text.StringUtils
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

private const val DEFAULT_SWEEP_INTERVAL = 20
private const val DEFAULT_CHESTS_PER_SWEEP = 50
private const val DEFAULT_NOTIFY_EVERY = 5

/** Periodically sells the contents of dirty sell chests. */
class SellChestTask(
    private val plugin: EcoPlugin,
    private val chests: SellChestService,
    private val selling: SellService,
    private val holograms: SellChestHolograms,
    private val messages: SellMessages
) : Tickable {
    private var tick = 0L
    private val warnedTypes: MutableSet<String> = ConcurrentHashMap.newKeySet()
    private val warnedOwners: MutableSet<UUID> = ConcurrentHashMap.newKeySet()

    override val tickInterval: Long
        get() = (plugin.configYml.getIntOrNull("sell-chests.sweep-interval") ?: DEFAULT_SWEEP_INTERVAL)
            .coerceAtLeast(1)
            .toLong()

    override fun tick() {
        tick += tickInterval
        sweep(tick)
    }

    fun sweep(nowTick: Long) {
        var budget = plugin.configYml.getIntOrNull("sell-chests.max-chests-per-sweep") ?: DEFAULT_CHESTS_PER_SWEEP

        for (chest in chests.index.dirty()) {
            if (budget <= 0) break

            val type = chests.find(chest.typeId)
            if (type == null) {
                if (warnedTypes.add(chest.typeId)) {
                    plugin.logger.warning(
                        "Sell chest type '${chest.typeId}' no longer exists; those chests will not sell."
                    )
                }
                chest.dirty = false
                continue
            }

            if (nowTick - chest.lastSoldTick < type.sellInterval) continue

            val location = chest.key.location()
            if (location == null) {
                chests.index.remove(chest.key)
                continue
            }

            if (location.isReachable()) {
                if (sellChest(chest, type, nowTick)) budget--
                continue
            }

            if (chest.queued) continue
            chest.queued = true
            budget--
            plugin.scheduler.at(location).run {
                chest.queued = false
                if (chest.dirty) sellChest(chest, type, nowTick)
            }
        }
    }

    private fun sellChest(chest: IndexedChest, type: SellChestType, nowTick: Long): Boolean {
        val block = chest.key.block()
        val container = block?.liveState as? Container
        if (block == null || container == null || SellChestData.read(container) == null) {
            chests.index.remove(chest.key)
            return false
        }

        val seller = sellerFor(chest) ?: return false

        val result = selling.sell(
            SellRequest(
                seller = seller,
                source = SellSource.CHEST,
                target = InventoryTarget(container.inventory),
                filter = type.filter,
                extraMultiplier = 1.0,
                applyEventMultiplier = false,
                bypass = type.bypass
            ),
            location = block.location
        )

        chest.lastSoldTick = nowTick
        chest.dirty = false
        chest.blockedByUnsellable = type.overflow == Overflow.STOP && result.unsold.isNotEmpty()

        afterSale(chest, type, seller, result)
        return true
    }

    /** The seller for this chest right now, or null to leave it dirty and try later. */
    private fun sellerFor(chest: IndexedChest): Seller? {
        Bukkit.getPlayer(chest.owner)?.let { return Seller.Online(it) }

        if (plugin.configYml.getBoolOrNull("sell-chests.offline-selling.enabled") != true) {
            return null
        }

        val owner = Bukkit.getOfflinePlayer(chest.owner)
        val allowed = chests.earnings.isAllowed(owner)
        return Seller.Offline(owner) { OfflineEligibility.isEligible(it, allowed) }
    }

    private fun recordStats(chest: IndexedChest, type: SellChestType, result: SellResult) {
        val block = chest.key.block() ?: return
        val totals = SellChestData.readTotals(block) + result.totals()
        SellChestData.writeTotals(block, totals)
        holograms.show(chest.key, type, chest.owner, totals)
    }

    private fun afterSale(chest: IndexedChest, type: SellChestType, seller: Seller, result: SellResult) {
        if (result.soldUnits > 0) {
            recordStats(chest, type, result)
        }

        if (seller is Seller.Offline) {
            if (result.soldUnits > 0) {
                chests.earnings.add(seller.owner, result.economyTotal, result.soldUnits)
            }
            if (result.failed.isNotEmpty() && warnedOwners.add(chest.owner)) {
                plugin.logger.warning(
                    "Offline payout failed for ${seller.owner.name ?: chest.owner}; " +
                        "your economy plugin may not support offline deposits."
                )
            }
            return
        }

        if (result.soldUnits == 0) return

        val player = (seller as Seller.Online).player
        if (!type.notify) return

        chest.sellsSinceNotify++
        val every = plugin.configYml.getIntOrNull("sell-chests.notify-every") ?: DEFAULT_NOTIFY_EVERY
        if (chest.sellsSinceNotify < every) return
        chest.sellsSinceNotify = 0

        player.asAudience().sendActionBar(
            StringUtils.toComponent(
                plugin.langYml.getFormattedString("messages.sellchest.sold")
                    .replace(oldValue = "%amount%", newValue = result.soldUnits.toString())
                    .replace(oldValue = "%price%", newValue = messages.display(result, player))
            )
        )
    }
}
