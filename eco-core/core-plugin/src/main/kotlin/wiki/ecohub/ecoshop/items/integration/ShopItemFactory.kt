package wiki.ecohub.ecoshop.items.integration

import wiki.ecohub.ecoshop.core.error.LoadContext
import wiki.ecohub.ecoshop.core.event.EventDispatcher
import wiki.ecohub.ecoshop.core.pricing.DynamicPricer
import wiki.ecohub.ecoshop.core.pricing.DynamicPricingConfig
import wiki.ecohub.ecoshop.items.service.ItemCounters
import wiki.ecohub.ecoshop.items.service.ItemPricing
import wiki.ecohub.ecoshop.items.service.ShopItem
import wiki.ecohub.config.Config

/** Builds the shop items in a category's `items` list. */
class ShopItemFactory(
    private val settings: ShopItemSettings,
    private val pricer: DynamicPricer,
    private val events: EventDispatcher
) {
    /** The shop item [config] describes, or null after reporting why it cannot be one. */
    fun create(config: Config, categoryPricing: DynamicPricingConfig?, context: LoadContext): ShopItem? {
        val item = ShopItem(
            config,
            ItemPricing(parseItemDynamicPricing(config, categoryPricing), pricer),
            settings,
            ItemCounters(config.getString("id")),
            events,
            context.violationContext.with("shop item ${config.getString("id")}")
        )

        val problem = problemWith(item)
        if (problem != null) {
            context.violation(param = "items", message = problem)
            return null
        }

        if (settings.registerPermissions) {
            ShopItemPermissions.register(item.id)
        }
        return item
    }

    private fun problemWith(item: ShopItem): String? {
        val id = item.id
        return when {
            item.item != null && item.item.getItem().amount != 1 ->
                "Item $id is buying/selling an item with a stack size greater than 1. If you want to sell " +
                    "more than one item at a time, use the buy amount amount option."
            item.hasAltBuy && item.isSellable -> "Item $id cannot be both alt-buyable and sellable!"
            item.hasAltBuy && !item.isBuyable -> "Item $id must be buyable in order to be alt buyable!"
            else -> null
        }
    }
}
