package wiki.ecohub.ecoshop.effectssystem.triggers

import org.bukkit.Location
import org.bukkit.entity.Player
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

object TriggerUseSellWand : Trigger("use_sell_wand") {
    override val description =
        "Fires when the player sells a container's contents with a sell wand or the sell_container effect."

    override val categories = setOf("economy")

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.LOCATION,
        TriggerParameter.VALUE,
        TriggerParameter.ALT_VALUE
    )

    override val parameterDescriptions = mapOf(
        TriggerParameter.LOCATION to "The location of the container that was sold from.",
        TriggerParameter.VALUE to "The money earned, counting eco:economy prices only.",
        TriggerParameter.ALT_VALUE to "The number of items sold."
    )

    fun fire(player: Player, location: Location, economyTotal: Double, units: Int) {
        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                location = location,
                value = economyTotal,
                altValue = units.toDouble()
            )
        )
    }
}
