package wiki.ecohub.ecoshop.effectssystem.triggers

import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import wiki.ecohub.ecoshop.api.event.EcoShopSellEvent
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

object TriggerSellItem : Trigger("sell_item") {
    override val description = "Fires when the player sells an item to the shop."

    override val categories = setOf("economy")

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.LOCATION,
        TriggerParameter.EVENT,
        TriggerParameter.VALUE
    )

    override val parameterDescriptions = mapOf(
        TriggerParameter.VALUE to "The total sell value of the items."
    )

    /** Fires for the whole sale, late enough that other plugins have set the multiplier. */
    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    fun handle(event: EcoShopSellEvent) {
        val player = event.player

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                location = player.location,
                event = event,
                value = event.value * event.amount * event.multiplier
            )
        )
    }
}
