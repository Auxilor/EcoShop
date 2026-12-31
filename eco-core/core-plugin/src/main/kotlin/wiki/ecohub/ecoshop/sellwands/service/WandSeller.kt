package wiki.ecohub.ecoshop.sellwands.service

import org.bukkit.block.Block
import org.bukkit.block.Container
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.ecoshop.api.sell.SellSource
import wiki.ecohub.ecoshop.core.text.ShopText
import wiki.ecohub.ecoshop.effectssystem.triggers.TriggerUseSellWand
import wiki.ecohub.ecoshop.selling.service.InventoryTarget
import wiki.ecohub.ecoshop.selling.service.SellRequest
import wiki.ecohub.ecoshop.selling.service.SellResult
import wiki.ecohub.ecoshop.selling.service.SellService
import wiki.ecohub.ecoshop.selling.service.Seller
import wiki.ecohub.ecoshop.selling.ui.SellMessages
import wiki.ecohub.ecoshop.sellwands.model.WandLimits
import wiki.ecohub.ecoshop.sellwands.model.WandProfile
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
        val denial = denial(player, profile, consumeFromHand)

        if (denial != null) {
            player.sendMessage(denial)
        }

        return denial == null && sell(player, block, container, profile, consumeFromHand)
    }

    private fun denial(player: Player, profile: WandProfile, consumeFromHand: Boolean): String? {
        val conditions = profile.conditions

        return when {
            !player.hasPermission("ecoshop.sellwand.use") -> {
                plugin.langYml.getMessage("sellwand.no-permission")
            }

            conditions != null && !conditions.areMet(player.toDispatcher(), EmptyProvidedHolder) -> {
                conditions.areMetAndTrigger(TriggerData(player = player).dispatch(player.toDispatcher()))
                plugin.langYml.getMessage("sellwand.missing-requirements")
            }

            consumeFromHand && wandItem.usesOf(player.inventory.itemInMainHand) == 0 -> {
                plugin.langYml.getMessage("sellwand.no-uses")
            }

            else -> {
                profile.limits?.let { limitDenial(player, it) }
            }
        }
    }

    private fun limitDenial(player: Player, limits: WandLimits): String? =
        when (val check = limiter.check(player, limits)) {
            is LimitCheck.OnCooldown -> {
                plugin.langYml.getMessage("sellwand.on-cooldown")
                    .replace(oldValue = "%time%", newValue = ((check.remainingMillis + 999) / 1000).toString())
            }

            is LimitCheck.PeriodExhausted -> {
                plugin.langYml.getMessage("sellwand.period-limit")
                    .replace(oldValue = "%time%", newValue = formatCompactDuration(check.resetsInSeconds.toLong()))
            }

            LimitCheck.Allowed -> {
                null
            }
        }

    private fun sell(
        player: Player,
        block: Block,
        container: Container,
        profile: WandProfile,
        consumeFromHand: Boolean
    ): Boolean {
        val result = selling.sell(requestFor(player, container, profile), location = block.location)

        if (result.soldUnits == 0) {
            player.sendMessage(plugin.langYml.getMessage("sellwand.nothing-sold"))
        } else {
            val usesAfter = consumeUse(player, profile, consumeFromHand, result)

            profile.limits?.let { limiter.recordUse(player, it) }

            TriggerUseSellWand.fire(player, block.location, result.economyTotal, result.soldUnits)

            PlayableSound.create(plugin.configYml.getSubsection("sell-wands.sound"))?.playTo(player)

            player.sendMessage(
                plugin.langYml.getMessage("sellwand.sold")
                    .replace(oldValue = "%amount%", newValue = result.soldUnits.toString())
                    .replace(oldValue = "%price%", newValue = messages.display(result, player))
                    .replace(oldValue = "%uses%", newValue = text.count(usesAfter))
            )
        }

        return result.soldUnits > 0
    }

    private fun consumeUse(player: Player, profile: WandProfile, consumeFromHand: Boolean, result: SellResult): Int {
        val hand = player.inventory.itemInMainHand
        val usesBefore = if (consumeFromHand) wandItem.usesOf(hand) else -1
        val wand = profile.wand

        return if (consumeFromHand && wand != null) {
            val usesAfter = nextWandUses(usesBefore)

            if (usesAfter == 0 && wand.breakWhenEmpty) {
                hand.amount -= 1
            } else {
                wandItem.recordSale(hand, wand, usesAfter, result.totals(), player)
            }

            player.inventory.setItemInMainHand(hand.takeIf { it.amount > 0 })
            usesAfter
        } else {
            usesBefore
        }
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
