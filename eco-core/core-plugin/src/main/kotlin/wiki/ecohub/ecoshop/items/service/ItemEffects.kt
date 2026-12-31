package wiki.ecohub.ecoshop.items.service

import org.bukkit.entity.Player
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.core.stdlib.NamedValue
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.chain.Chain
import wiki.ecohub.rules.effect.Effects
import wiki.ecohub.rules.trigger.DispatchedTrigger
import wiki.ecohub.rules.trigger.TriggerBlank
import wiki.ecohub.rules.trigger.TriggerData

/** A shop item's `buy-effects` and `sell-effects`, run with `%amount%` set to the units traded. */
class ItemEffects(config: Config, context: ViolationContext) {
    private val buyEffects = Effects.compileChain(
        listOf("effects", "buy-effects").flatMap { config.getSubsections(it) },
        context.with("buy-effects")
    )

    private val sellEffects = Effects.compileChain(config.getSubsections("sell-effects"), context.with("sell-effects"))

    /** Runs the buy effects for [player] buying [units] at [altValue] in total. */
    fun triggerBuy(player: Player, units: Int, altValue: Double) {
        buyEffects?.let { trigger(it, player, units, altValue) }
    }

    /** Runs the sell effects for [player] selling [units] for [altValue] in total. */
    fun triggerSell(player: Player, units: Int, altValue: Double) {
        sellEffects?.let { trigger(it, player, units, altValue) }
    }

    private fun trigger(chain: Chain, player: Player, units: Int, altValue: Double) {
        chain.trigger(
            DispatchedTrigger(
                player.toDispatcher(),
                TriggerBlank,
                TriggerData(
                    player = player,
                    location = player.location,
                    item = player.inventory.itemInMainHand,
                    value = units.toDouble(),
                    altValue = altValue
                )
            ).apply {
                addPlaceholder(NamedValue("amount", units))
            }
        )
    }
}
