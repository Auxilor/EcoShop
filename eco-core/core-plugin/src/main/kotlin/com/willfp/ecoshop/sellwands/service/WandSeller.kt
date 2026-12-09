package com.willfp.ecoshop.sellwands.service

import com.willfp.ecoshop.api.sell.SellSource
import com.willfp.ecoshop.core.text.ShopText
import com.willfp.ecoshop.libreforge.triggers.TriggerUseSellWand
import com.willfp.ecoshop.selling.service.InventoryTarget
import com.willfp.ecoshop.selling.service.SellRequest
import com.willfp.ecoshop.selling.service.SellService
import com.willfp.ecoshop.selling.service.Seller
import com.willfp.ecoshop.selling.ui.SellMessages
import com.willfp.ecoshop.sellwands.model.WandProfile
import org.bukkit.block.Block
import org.bukkit.block.Container
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.game.sound.PlayableSound
import wiki.ecohub.rules.holder.EmptyProvidedHolder
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.ui.text.formatCompactDuration

/** Runs one wand use: checks, sale, and use/limit bookkeeping. Shared by the listener and the effect. */
class WandSeller(
    private val plugin: EcoPlugin,
    private val selling: SellService,
    private val wandItem: WandItem,
    /** Cooldowns and period limits of every wand type. */
    val limiter: WandLimiter,
    private val messages: SellMessages,
    private val text: ShopText
) {
    /** Returns true if anything was sold. */
    fun use(
        player: Player,
        block: Block,
        container: Container,
        profile: WandProfile,
        consumeFromHand: Boolean
    ): Boolean {
        if (!player.hasPermission("ecoshop.sellwand.use")) {
            player.sendMessage(plugin.langYml.getMessage("sellwand.no-permission"))
            return false
        }

        val conditions = profile.conditions
        if (conditions != null && !conditions.areMet(player.toDispatcher(), EmptyProvidedHolder)) {
            conditions.areMetAndTrigger(TriggerData(player = player).dispatch(player.toDispatcher()))
            player.sendMessage(plugin.langYml.getMessage("sellwand.missing-requirements"))
            return false
        }

        val hand = player.inventory.itemInMainHand
        val usesBefore = if (consumeFromHand) wandItem.usesOf(hand) else -1
        if (consumeFromHand && usesBefore == 0) {
            player.sendMessage(plugin.langYml.getMessage("sellwand.no-uses"))
            return false
        }

        val limits = profile.limits
        if (limits != null) {
            when (val check = limiter.check(player, limits)) {
                is LimitCheck.OnCooldown -> {
                    player.sendMessage(
                        plugin.langYml.getMessage("sellwand.on-cooldown")
                            .replace(oldValue = "%time%", newValue = ((check.remainingMillis + 999) / 1000).toString())
                    )
                    return false
                }

                is LimitCheck.PeriodExhausted -> {
                    player.sendMessage(
                        plugin.langYml.getMessage("sellwand.period-limit")
                            .replace(
                                oldValue = "%time%",
                                newValue = formatCompactDuration(check.resetsInSeconds.toLong())
                            )
                    )
                    return false
                }

                LimitCheck.Allowed -> Unit
            }
        }

        val result = selling.sell(requestFor(player, container, profile), location = block.location)

        if (result.soldUnits == 0) {
            player.sendMessage(plugin.langYml.getMessage("sellwand.nothing-sold"))
            return false
        }

        var usesAfter = usesBefore
        val wand = profile.wand
        if (consumeFromHand && wand != null) {
            usesAfter = nextWandUses(usesBefore)
            if (usesAfter == 0 && wand.breakWhenEmpty) {
                hand.amount -= 1
            } else {
                wandItem.recordSale(hand, wand, usesAfter, result.totals(), player)
            }
            player.inventory.setItemInMainHand(hand.takeIf { it.amount > 0 })
        }

        if (limits != null) {
            limiter.recordUse(player, limits)
        }

        TriggerUseSellWand.fire(player, block.location, result.economyTotal, result.soldUnits)

        PlayableSound.create(plugin.configYml.getSubsection("sell-wands.sound"))?.playTo(player)

        player.sendMessage(
            plugin.langYml.getMessage("sellwand.sold")
                .replace(oldValue = "%amount%", newValue = result.soldUnits.toString())
                .replace(oldValue = "%price%", newValue = messages.display(result, player))
                .replace(oldValue = "%uses%", newValue = text.count(usesAfter))
        )

        return true
    }

    companion object {
        fun requestFor(player: Player, container: Container, profile: WandProfile) = SellRequest(
            seller = Seller.Online(player),
            source = SellSource.WAND,
            target = InventoryTarget(container.inventory),
            filter = profile.filter,
            extraMultiplier = profile.multiplier,
            applyEventMultiplier = true,
            maxItems = profile.maxItems,
            maxValue = profile.maxValue,
            bypass = profile.bypass
        )
    }
}
