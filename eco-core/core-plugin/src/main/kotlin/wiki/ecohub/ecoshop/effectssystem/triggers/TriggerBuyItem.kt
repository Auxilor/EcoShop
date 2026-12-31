package wiki.ecohub.ecoshop.effectssystem.triggers

import org.bukkit.event.EventHandler
import wiki.ecohub.ecoshop.api.event.EcoShopBuyEvent
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

object TriggerBuyItem : Trigger("buy_item") {
    override val description = "Fires when the player buys an item from the shop."

    override val categories = setOf("economy")

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.LOCATION,
        TriggerParameter.EVENT,
        TriggerParameter.VALUE
    )

    override val parameterDescriptions = mapOf(
        TriggerParameter.VALUE to "The price the player paid for the item"
    )

    @EventHandler(ignoreCancelled = true)
    fun handle(event: EcoShopBuyEvent) {
        val player = event.player

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                location = player.location,
                event = event,
                value = event.value
            )
        )
    }
}
