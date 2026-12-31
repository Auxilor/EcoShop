package wiki.ecohub.ecoshop.items.integration

import wiki.ecohub.ecoshop.items.service.ShopItemService
import wiki.ecohub.core.Eco

private val OLD_TYPE = Regex("""[\w.]+\.PriceFactory(\w+)\$\w+""")

private val NEW_TYPES = mapOf(
    "Currency" to "ecobits:",
    "PlayerPoints" to "eco:player-points",
    "CoinsEngine" to "eco:coins-engine:",
    "RedisEconomy" to "eco:redis-economy:",
    "RoyaleEconomy" to "eco:royale-economy:",
    "UltraEconomy" to "eco:ultra-economy:"
)

/**
 * The type in [current] that [saved] now has. Sell totals saved before 2027.01 have the class name
 * of the price, which does not say the currency. They count as the first currency of that plugin
 * that a shop item sells for.
 */
internal fun currentPriceType(saved: String, current: Sequence<String>): String {
    if (!OLD_TYPE.containsMatchIn(saved)) return saved
    val wanted = saved.split(',').map { part ->
        OLD_TYPE.replace(part) { NEW_TYPES[it.groupValues[1]] ?: it.value }
    }
    return current.firstOrNull { type ->
        val parts = type.split(',')
        parts.size == wanted.size && parts.zip(wanted).all { (part, new) -> part.isTypeOrCurrencyOf(new) }
    } ?: saved
}

private fun String.isTypeOrCurrencyOf(wanted: String): Boolean =
    if (wanted.endsWith(':')) startsWith(wanted) else this == wanted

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
