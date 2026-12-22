package wiki.ecohub.ecoshop.core.pricing

/** Dynamic pricing for one price of a shop item: buy, alt-buy or sell. */
data class PriceDynamicConfig(
    val enabled: Boolean,
    val maxIncrease: Double,
    val maxDecrease: Double,
    val formula: String?
)

/** Dynamic pricing for a category or a shop item, with its counter decay. */
data class DynamicPricingConfig(
    val buy: PriceDynamicConfig,
    val altBuy: PriceDynamicConfig,
    val sell: PriceDynamicConfig,
    val decayEnabled: Boolean = false,
    val decayRate: Double = 0.0,
    val decayPeriodMinutes: Int = 1440
)
