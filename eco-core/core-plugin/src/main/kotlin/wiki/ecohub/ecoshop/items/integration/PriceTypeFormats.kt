package wiki.ecohub.ecoshop.items.integration

import wiki.ecohub.ecoshop.items.service.ShopItemService
import wiki.ecohub.core.Eco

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
}
