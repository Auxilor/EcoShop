package wiki.ecohub.ecoshop.items.integration

import wiki.ecohub.ecoshop.core.pricing.DynamicPricingConfig
import wiki.ecohub.ecoshop.core.pricing.PriceDynamicConfig
import wiki.ecohub.config.Config
import wiki.ecohub.ui.text.StringUtils

private const val DEFAULT_MAX_INCREASE = 2.0
private const val DEFAULT_DECAY_PERIOD = 1440

private val PRICE_KEYS = listOf("buy", "alt-buy", "sell")

/** Reads a category's `dynamic-pricing` section. */
fun parseCategoryDynamicPricing(config: Config, parent: DynamicPricingConfig? = null): DynamicPricingConfig {
    val decayEnabled = config.getBoolOrNull("decay.enabled") ?: parent?.decayEnabled
    return DynamicPricingConfig(
        buy = parseCategoryType(config, "buy", parent?.buy),
        altBuy = parseCategoryType(config, "alt-buy", parent?.altBuy),
        sell = parseCategoryType(config, "sell", parent?.sell),
        decayEnabled = decayEnabled == true,
        decayRate = config.getDoubleOrNull("decay.rate") ?: parent?.decayRate ?: 0.0,
        decayPeriodMinutes = config.getIntOrNull("decay.period") ?: parent?.decayPeriodMinutes ?: DEFAULT_DECAY_PERIOD
    )
}

private fun parseCategoryType(config: Config, key: String, parentType: PriceDynamicConfig?): PriceDynamicConfig {
    val enabled = config.getBoolOrNull("enabled") == true && config.getBoolOrNull("$key.enabled") != false
    val maxIncrease = config.getDoubleOrNull("$key.max-increase")
        ?: config.getDoubleOrNull("max-increase")
        ?: parentType?.maxIncrease
        ?: DEFAULT_MAX_INCREASE
    val maxDecrease = config.getDoubleOrNull("$key.max-decrease")
        ?: config.getDoubleOrNull("max-decrease")
        ?: parentType?.maxDecrease
        ?: 0.0
    val formula = if (enabled) {
        config.getStringOrNull("$key.formula", false, StringUtils.FormatOption.WITHOUT_PLACEHOLDERS)
            ?: parentType?.formula
    } else {
        null
    }
    return PriceDynamicConfig(enabled, maxIncrease, maxDecrease, formula)
}

/**
 * The dynamic pricing of one shop item: its category's, with each price's own
 * `dynamic-pricing` section laid over it. Null if neither sets any.
 */
fun parseItemDynamicPricing(config: Config, category: DynamicPricingConfig?): DynamicPricingConfig? {
    val overridden = PRICE_KEYS.any { config.has(it) && config.getSubsection(it).has("dynamic-pricing") }
    if (!overridden) {
        return category
    }

    return DynamicPricingConfig(
        buy = parseItemType(config, "buy", category?.buy),
        altBuy = parseItemType(config, "alt-buy", category?.altBuy),
        sell = parseItemType(config, "sell", category?.sell),
        decayEnabled = category?.decayEnabled == true,
        decayRate = category?.decayRate ?: 0.0,
        decayPeriodMinutes = category?.decayPeriodMinutes ?: DEFAULT_DECAY_PERIOD
    )
}

private fun parseItemType(config: Config, priceKey: String, parentType: PriceDynamicConfig?): PriceDynamicConfig {
    val fallback = parentType ?: PriceDynamicConfig(
        enabled = false,
        maxIncrease = DEFAULT_MAX_INCREASE,
        maxDecrease = 0.0,
        formula = null
    )
    val dynamic = config.takeIf { it.has(priceKey) }
        ?.getSubsection(priceKey)
        ?.takeIf { it.has("dynamic-pricing") }
        ?.getSubsection("dynamic-pricing")
        ?: return fallback

    val configuredEnabled = dynamic.getBoolOrNull("enabled") ?: parentType?.enabled
    val enabled = configuredEnabled == true
    val formula = if (enabled) {
        dynamic.getStringOrNull("formula", false, StringUtils.FormatOption.WITHOUT_PLACEHOLDERS)
            ?: parentType?.formula
    } else {
        null
    }
    return PriceDynamicConfig(
        enabled = enabled,
        maxIncrease = dynamic.getDoubleOrNull("max-increase") ?: parentType?.maxIncrease ?: DEFAULT_MAX_INCREASE,
        maxDecrease = dynamic.getDoubleOrNull("max-decrease") ?: parentType?.maxDecrease ?: 0.0,
        formula = formula
    )
}
