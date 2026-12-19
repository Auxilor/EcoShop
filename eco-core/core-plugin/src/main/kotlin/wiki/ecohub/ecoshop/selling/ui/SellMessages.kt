package wiki.ecohub.ecoshop.selling.ui

import wiki.ecohub.ecoshop.core.text.ShopText
import wiki.ecohub.ecoshop.selling.service.SellResult
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.price.CombinedDisplayPrice
import wiki.ecohub.ui.text.formatEco

/** Standard chat feedback for completed sales. */
class SellMessages(
    private val plugin: EcoPlugin,
    private val text: ShopText
) {
    fun soldMultiple(player: Player, result: SellResult) {
        player.sendMessage(
            plugin.langYml.getMessage("sold-multiple")
                .replace(oldValue = "%amount%", newValue = result.soldUnits.toString())
                .replace(oldValue = "%price%", newValue = display(result, player))
        )
    }

    fun soldItem(player: Player, displayName: String, result: SellResult) {
        player.sendMessage(
            plugin.langYml.getMessage("sold-item")
                .replace(oldValue = "%amount%", newValue = result.soldUnits.toString())
                .replace(oldValue = "%item%", newValue = displayName)
                .replace(oldValue = "%price%", newValue = display(result, player))
        )
    }

    /** Combined price display for messages, e.g. "$120 and 3 Crystals". */
    fun display(result: SellResult, player: Player): String {
        val builder = CombinedDisplayPrice.builder(player)
        for (line in result.paid) {
            val price = line.candidate.sellPrice ?: continue
            builder.add(price, line.multiplier)
        }
        return text.multiple(builder.build().displayStrings.toList()).formatEco(player)
    }
}
