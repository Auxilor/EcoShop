package wiki.ecohub.ecoshop.items.service

import wiki.ecohub.ecoshop.core.lifecycle.Tickable

private const val ONE_MINUTE = 1200L

/** Decays the dynamic pricing counters of every shop item with activity, once a minute. */
class DynamicPricingDecay(
    private val items: ShopItemService
) : Tickable {
    override val tickInterval = ONE_MINUTE

    override fun tick() {
        for (item in items.all()) {
            val config = item.dynamicPricing ?: continue
            if (item.dynamicState.hasActivity()) {
                item.dynamicState.applyDecay(config)
            }
        }
    }
}
