package wiki.ecohub.ecoshop.sellchests.service

import wiki.ecohub.ecoshop.api.sell.SellSource
import wiki.ecohub.ecoshop.core.lifecycle.Tickable
import wiki.ecohub.ecoshop.core.world.liveState
import wiki.ecohub.ecoshop.sellchests.model.IndexedChest
import wiki.ecohub.ecoshop.sellchests.model.OfflineEligibility
import wiki.ecohub.ecoshop.sellchests.model.Overflow
import wiki.ecohub.ecoshop.sellchests.ui.SellChestHolograms
import wiki.ecohub.ecoshop.selling.service.InventoryTarget
import wiki.ecohub.ecoshop.selling.service.SellRequest
import wiki.ecohub.ecoshop.selling.service.SellResult
import wiki.ecohub.ecoshop.selling.service.SellService
import wiki.ecohub.ecoshop.selling.service.Seller
import wiki.ecohub.ecoshop.selling.ui.SellMessages
import org.bukkit.Bukkit
import org.bukkit.block.Container
import org.bukkit.entity.Player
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
            if (budget <= 0) {
                break
            }

            budget -= sweepChest(chest, nowTick)
        }
    }

    private fun sweepChest(chest: IndexedChest, nowTick: Long): Int {
        val type = chests.find(chest.typeId)

        return when {
            type == null -> {
                if (warnedTypes.add(chest.typeId)) {
                    plugin.logger.warning(
                        "Sell chest type '${chest.typeId}' no longer exists; those chests will not sell."
                    )
                }
                chest.dirty = false
                0
            }

            nowTick - chest.lastSoldTick < type.sellInterval -> {
                0
            }

            else -> {
                sellOrQueue(chest, type, nowTick)
            }
        }
    }

    private fun sellOrQueue(chest: IndexedChest, type: SellChestType, nowTick: Long): Int {
        val location = chest.key.location()

        return when {
            location == null -> {
                chests.index.remove(chest.key)
                0
            }

            location.isReachable() -> {
                if (sellChest(chest, type, nowTick)) 1 else 0
            }

            chest.queued -> {
                0
            }

            else -> {
                chest.queued = true
                plugin.scheduler.atLocation(location).run {
                    chest.queued = false
                    if (chest.dirty) sellChest(chest, type, nowTick)
                }
                1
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

        val seller = sellerFor(chest)

        if (seller != null) {
            sellFrom(chest, type, seller, container, nowTick)
        }

        return seller != null
    }

    private fun sellFrom(
        chest: IndexedChest,
        type: SellChestType,
        seller: Seller,
        container: Container,
        nowTick: Long
    ) {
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
            location = container.location
        )

        chest.lastSoldTick = nowTick
        chest.dirty = false
        chest.blockedByUnsellable = type.overflow == Overflow.STOP && result.unsold.isNotEmpty()

        afterSale(chest, type, seller, result)
    }

    private fun sellerFor(chest: IndexedChest): Seller? {
        val online = Bukkit.getPlayer(chest.owner)

        return when {
            online != null -> {
                Seller.Online(online)
            }

            plugin.configYml.getBoolOrNull("sell-chests.offline-selling.enabled") != true -> {
                null
            }

            else -> {
                val owner = Bukkit.getOfflinePlayer(chest.owner)
                val allowed = chests.earnings.isAllowed(owner)
                Seller.Offline(owner) { OfflineEligibility.isEligible(it, allowed) }
            }
        }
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
            afterOfflineSale(chest, seller, result)
        } else if (seller is Seller.Online && result.soldUnits > 0 && type.notify) {
            notifySale(chest, seller.player, result)
        }
    }

    private fun afterOfflineSale(chest: IndexedChest, seller: Seller.Offline, result: SellResult) {
        if (result.soldUnits > 0) {
            chests.earnings.add(seller.owner, result.economyTotal, result.soldUnits)
        }

        if (result.failed.isNotEmpty() && warnedOwners.add(chest.owner)) {
            plugin.logger.warning(
                "Offline payout failed for ${seller.owner.name ?: chest.owner}; " +
                    "your economy plugin may not support offline deposits."
            )
        }
    }

    private fun notifySale(chest: IndexedChest, player: Player, result: SellResult) {
        chest.sellsSinceNotify++
        val every = plugin.configYml.getIntOrNull("sell-chests.notify-every") ?: DEFAULT_NOTIFY_EVERY

        if (chest.sellsSinceNotify >= every) {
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
}
