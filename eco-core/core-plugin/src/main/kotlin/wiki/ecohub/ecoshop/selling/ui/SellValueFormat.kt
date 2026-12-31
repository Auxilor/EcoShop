package wiki.ecohub.ecoshop.selling.ui

import wiki.ecohub.ecoshop.core.text.ShopText
import wiki.ecohub.ecoshop.selling.model.SellTotals
import org.bukkit.entity.Player
import wiki.ecohub.math.NumberUtils
import wiki.ecohub.ui.text.StringUtils

internal fun renderValues(totals: SellTotals, formatFor: (String) -> String?): List<String> =
    totals.values.map { (type, value) ->
        (formatFor(type) ?: "%value%")
            .replace(oldValue = "%value%", newValue = NumberUtils.format(value))
            .replace(oldValue = "%value_commas%", newValue = NumberUtils.formatWithCommas(value))
    }

/** Renders [SellTotals] values with each price type's display format. */
class SellValueFormat(
    private val text: ShopText,
    /** The display format for a price type, or null if no shop item sells for it. */
    private val formatFor: (String) -> String?,
    /** The current name of a saved price type. */
    private val currentType: (String) -> String
) {
    /** e.g. "$1,500 and 6 Gems". [player] null (offline owner, holograms) skips player placeholders. */
    fun format(totals: SellTotals, player: Player?): String {
        val parts = renderValues(totals.renameTypes(currentType), formatFor).ifEmpty { listOf(NumberUtils.format(0.0)) }
        return StringUtils.format(text.multiple(parts), player, StringUtils.FormatOption.WITH_PLACEHOLDERS)
    }
}
