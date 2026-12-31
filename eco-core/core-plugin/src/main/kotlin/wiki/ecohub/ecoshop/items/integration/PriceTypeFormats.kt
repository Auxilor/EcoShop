package wiki.ecohub.ecoshop.items.integration

import wiki.ecohub.ecoshop.items.service.ShopItemService
import wiki.ecohub.core.Eco

private const val OLD_ECOBITS_TYPE = "com.willfp.ecobits.currencies.PriceFactoryCurrency\$PriceCurrency"
private val ECOBITS_TYPE = Regex("ecobits:[^,]+")

/**
 * The type in [current] that [saved] now has. EcoBits totals saved before 2027.01 all have
 * [OLD_ECOBITS_TYPE], which does not say the currency. They count as the first currency that a
 * shop item sells for.
 */
internal fun currentPriceType(saved: String, current: Sequence<String>): String =
    if (OLD_ECOBITS_TYPE in saved) {
        current.firstOrNull { type ->
            ECOBITS_TYPE.replace(input = type, replacement = Regex.escapeReplacement(OLD_ECOBITS_TYPE)) == saved
        } ?: saved
    } else {
        saved
    }

/** The display format of each sell price type, from eco's `price-display` or the item's `sell.display`. */
class PriceTypeFormats(
    private val items: ShopItemService
) {
    fun formatFor(type: String): String? {
        val item = items.all().firstOrNull { it.sellPrice?.getIdentifier() == type } ?: return null
        val priceType = item.config.getString("sell.type")
        return Eco.get().getEcoPlugin().langYml.getSubsections("price-display")
            .firstOrNull { it.getString("type").equals(priceType, ignoreCase = true) }
            ?.getString("display")
            ?: item.config.getStringOrNull("sell.display")
    }

    fun currentType(saved: String): String =
        currentPriceType(saved, items.all().asSequence().mapNotNull { it.sellPrice?.getIdentifier() })
}
