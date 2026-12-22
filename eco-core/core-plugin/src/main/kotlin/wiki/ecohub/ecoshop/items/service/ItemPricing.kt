package wiki.ecohub.ecoshop.items.service

import wiki.ecohub.ecoshop.core.pricing.DynamicPricer
import wiki.ecohub.ecoshop.core.pricing.DynamicPricingConfig

/** How one item's prices move: its dynamic pricing [config], if it has any, and the [pricer] that applies it. */
class ItemPricing(
    val config: DynamicPricingConfig?,
    val pricer: DynamicPricer
)
