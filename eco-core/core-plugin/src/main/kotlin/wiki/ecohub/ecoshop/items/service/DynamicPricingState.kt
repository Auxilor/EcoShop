package wiki.ecohub.ecoshop.items.service

import wiki.ecohub.ecoshop.core.persistence.ItemKeys
import wiki.ecohub.ecoshop.core.pricing.DynamicPricingConfig
import wiki.ecohub.ecoshop.core.pricing.decayCounter
import wiki.ecohub.ecoshop.core.pricing.elapsedDecayPeriods
import org.bukkit.Bukkit
import wiki.ecohub.core.platform.profile

private const val SECONDS_PER_MINUTE = 60L
private const val MILLIS_PER_SECOND = 1000L

/**
 * Server-wide dynamic pricing counters and decay time for one shop item.
 */
class DynamicPricingState(id: String) {
    private val buysKey = ItemKeys.dynamicBuys(id)

    private val sellsKey = ItemKeys.dynamicSells(id)

    private val legacyLastDecayTimeKey = ItemKeys.legacyLastDecay(id)

    private val lastDecayTimeKey = ItemKeys.lastDecayTime(id)

    private val server
        get() = Bukkit.getServer().profile

    fun globalBuys(): Int = server.read(buysKey)

    fun globalSells(): Int = server.read(sellsKey)

    fun hasActivity(): Boolean = globalBuys() > 0 || globalSells() > 0

    fun addBuys(amount: Int) {
        server.write(buysKey, globalBuys() + amount)
    }

    fun addSells(amount: Int) {
        server.write(sellsKey, globalSells() + amount)
    }

    fun reset() {
        server.write(buysKey, 0)
        server.write(sellsKey, 0)
        server.write(lastDecayTimeKey, 0.0)
        server.write(legacyLastDecayTimeKey, 0)
    }

    fun applyDecay(config: DynamicPricingConfig) {
        if (!config.decayEnabled || config.decayRate <= 0.0) {
            return
        }

        val nowSeconds = System.currentTimeMillis() / MILLIS_PER_SECOND
        val lastDecay = server.read(lastDecayTimeKey).toLong().takeIf { it > 0 }
            ?: server.read(legacyLastDecayTimeKey).toLong()

        if (lastDecay == 0L) {
            server.write(lastDecayTimeKey, nowSeconds.toDouble())
            return
        }

        val periodSeconds = config.decayPeriodMinutes * SECONDS_PER_MINUTE
        val periods = elapsedDecayPeriods(nowSeconds - lastDecay, periodSeconds)
        if (periods >= 1) {
            server.write(buysKey, decayCounter(globalBuys(), config.decayRate, periods))
            server.write(sellsKey, decayCounter(globalSells(), config.decayRate, periods))
            server.write(lastDecayTimeKey, (lastDecay + periods * periodSeconds).toDouble())
        }
    }
}
