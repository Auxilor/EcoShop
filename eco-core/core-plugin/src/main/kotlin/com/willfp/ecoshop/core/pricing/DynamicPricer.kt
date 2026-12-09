package com.willfp.ecoshop.core.pricing

import java.util.concurrent.ConcurrentHashMap

/** Player-free dynamic pricing, shared by buying and every sell path. */
class DynamicPricer(
    private val evaluator: (String) -> Double,
    private val warn: (String) -> Unit
) {
    private val warned: MutableSet<String> = ConcurrentHashMap.newKeySet()

    /** The unit value after dynamic pricing, given the [buys] and [sells] counters. */
    fun value(config: PriceDynamicConfig?, baseValue: Double, buys: Int, sells: Int, warnKey: String): Double {
        val formula = config?.takeIf { it.enabled }?.formula ?: return baseValue

        val result = evaluator(
            formula
                .replace(oldValue = "%base_price%", newValue = baseValue.toString())
                .replace(oldValue = "%buys%", newValue = buys.toString())
                .replace(oldValue = "%sells%", newValue = sells.toString())
        )

        if (result.isNaN() || result.isInfinite() || (result == 0.0 && baseValue != 0.0)) {
            if (warned.add("$warnKey:$formula")) {
                warn("[EcoShop] Dynamic pricing formula failed for item '$warnKey': \"$formula\"")
            }
            return baseValue
        }

        val clamped = result.coerceIn(
            minimumValue = minOf(a = baseValue * config.maxDecrease, b = baseValue * config.maxIncrease),
            maximumValue = maxOf(a = baseValue * config.maxDecrease, b = baseValue * config.maxIncrease)
        )
        return Math.round(clamped * 100) / 100.0
    }

    /** [value] divided by [baseValue]; 1.0 when the base is not positive. */
    fun factor(config: PriceDynamicConfig?, baseValue: Double, buys: Int, sells: Int, warnKey: String): Double {
        if (baseValue <= 0) {
            return 1.0
        }
        return value(config, baseValue, buys, sells, warnKey) / baseValue
    }
}
