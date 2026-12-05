package com.willfp.ecoshop.items.integration

import com.willfp.ecoshop.core.pricing.DynamicPricingConfig
import com.willfp.ecoshop.core.pricing.PriceDynamicConfig
import wiki.ecohub.config.Config
import wiki.ecohub.ui.text.StringUtils

private const val DEFAULT_MAX_INCREASE = 2.0
private const val DEFAULT_DECAY_PERIOD = 1440

private val PRICE_KEYS = listOf("buy", "alt-buy", "sell")

/** Reads a category's `dynamic-pricing` section. */
fun parseCategoryDynamicPricing(config: Config, parent: DynamicPricingConfig? = null): DynamicPricingConfig {
    val globalEnabled = config.getBoolOrNull("enabled") == true
    val globalMaxIncrease = config.getDoubleOrNull("max-increase")
    val globalMaxDecrease = config.getDoubleOrNull("max-decrease")

    fun parseType(key: String, parentType: PriceDynamicConfig?): PriceDynamicConfig {
        val enabled = globalEnabled && config.getBoolOrNull("$key.enabled") != false
        val maxIncrease = config.getDoubleOrNull("$key.max-increase")
            ?: globalMaxIncrease
            ?: parentType?.maxIncrease
            ?: DEFAULT_MAX_INCREASE
        val maxDecrease = config.getDoubleOrNull("$key.max-decrease")
            ?: globalMaxDecrease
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

    val decayEnabled = config.getBoolOrNull("decay.enabled") ?: parent?.decayEnabled
    return DynamicPricingConfig(
        buy = parseType("buy", parent?.buy),
        altBuy = parseType("alt-buy", parent?.altBuy),
        sell = parseType("sell", parent?.sell),
        decayEnabled = decayEnabled == true,
        decayRate = config.getDoubleOrNull("decay.rate") ?: parent?.decayRate ?: 0.0,
        decayPeriodMinutes = config.getIntOrNull("decay.period") ?: parent?.decayPeriodMinutes ?: DEFAULT_DECAY_PERIOD
    )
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
    if (!config.has(priceKey)) {
        return fallback
    }
    val section = config.getSubsection(priceKey)
    if (!section.has("dynamic-pricing")) {
        return fallback
    }

    val dynamic = section.getSubsection("dynamic-pricing")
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
