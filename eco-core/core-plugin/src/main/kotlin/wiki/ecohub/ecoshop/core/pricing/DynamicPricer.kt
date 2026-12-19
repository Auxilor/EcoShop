package wiki.ecohub.ecoshop.core.pricing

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

        val usable = result.isFinite() && !(result == 0.0 && baseValue != 0.0)

        if (!usable && warned.add("$warnKey:$formula")) {
            warn("[EcoShop] Dynamic pricing formula failed for item '$warnKey': \"$formula\"")
        }

        return if (usable) {
            val clamped = result.coerceIn(
                minimumValue = minOf(a = baseValue * config.maxDecrease, b = baseValue * config.maxIncrease),
                maximumValue = maxOf(a = baseValue * config.maxDecrease, b = baseValue * config.maxIncrease)
            )
            Math.round(clamped * CENTS_PER_UNIT) / CENTS_PER_UNIT
        } else {
            baseValue
        }
    }

    /** [value] divided by [baseValue]; 1.0 when the base is not positive. */
    fun factor(config: PriceDynamicConfig?, baseValue: Double, buys: Int, sells: Int, warnKey: String): Double {
        if (baseValue <= 0) {
            return 1.0
        }
        return value(config, baseValue, buys, sells, warnKey) / baseValue
    }

    private companion object {
        const val CENTS_PER_UNIT = 100.0
    }
}
