package wiki.ecohub.ecoshop.core.pricing

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.util.concurrent.CopyOnWriteArrayList

class DynamicPricerTest {
    private val warnings = CopyOnWriteArrayList<String>()

    private val pricer = DynamicPricer(::evalSimple, warnings::add)

    @Test
    fun `disabled config returns base`() {
        val cfg = PriceDynamicConfig(
            enabled = false,
            maxIncrease = 2.0,
            maxDecrease = 0.5,
            formula = "%base_price% * 2"
        )
        assertEquals(10.0, pricer.value(config = cfg, baseValue = 10.0, buys = 0, sells = 100, warnKey = "x"))
    }

    @Test
    fun `null config returns base`() {
        assertEquals(10.0, pricer.value(null, 10.0, 0, 0, "x"))
        assertEquals(1.0, pricer.factor(null, 10.0, 0, 0, "x"))
    }

    @Test
    fun `formula substitutes counters`() {
        val cfg = PriceDynamicConfig(
            enabled = true,
            maxIncrease = 2.0,
            maxDecrease = 0.1,
            formula = "%base_price% - %sells%"
        )
        assertEquals(7.0, pricer.value(config = cfg, baseValue = 10.0, buys = 0, sells = 3, warnKey = "x"))
    }

    @Test
    fun `result clamps to max decrease`() {
        val cfg = PriceDynamicConfig(
            enabled = true,
            maxIncrease = 2.0,
            maxDecrease = 0.5,
            formula = "%base_price% - %sells%"
        )
        assertEquals(5.0, pricer.value(config = cfg, baseValue = 10.0, buys = 0, sells = 9, warnKey = "x"))
    }

    @Test
    fun `result rounds to two decimals`() {
        val cfg = PriceDynamicConfig(
            enabled = true,
            maxIncrease = 2.0,
            maxDecrease = 0.0,
            formula = "%base_price% * 0.33333"
        )
        assertEquals(3.33, pricer.value(cfg, 10.0, 0, 0, "x"))
    }

    @Test
    fun `zero result warns once`() {
        val cfg = PriceDynamicConfig(enabled = true, maxIncrease = 2.0, maxDecrease = 0.0, formula = "%base_price% * 0")
        assertEquals(10.0, pricer.value(cfg, 10.0, 0, 0, "item"))
        assertEquals(10.0, pricer.value(cfg, 10.0, 0, 0, "item"))
        assertEquals(1, warnings.size)
    }

    @Test
    fun `factor is value over base`() {
        val cfg = PriceDynamicConfig(
            enabled = true,
            maxIncrease = 2.0,
            maxDecrease = 0.1,
            formula = "%base_price% - %sells%"
        )
        assertEquals(0.8, pricer.factor(config = cfg, baseValue = 10.0, buys = 0, sells = 2, warnKey = "x"), 1e-9)
        assertEquals(1.0, pricer.factor(config = cfg, baseValue = 0.0, buys = 0, sells = 2, warnKey = "x"))
    }

    @Test
    fun `elapsed counts whole periods`() {
        assertEquals(0L, elapsedDecayPeriods(elapsedSeconds = 59, periodSeconds = 60))
        assertEquals(1L, elapsedDecayPeriods(elapsedSeconds = 60, periodSeconds = 60))
        assertEquals(10L, elapsedDecayPeriods(elapsedSeconds = 659, periodSeconds = 60))
        assertEquals(1L, elapsedDecayPeriods(elapsedSeconds = 5, periodSeconds = 0))
    }

    @Test
    fun `one period decays one step`() {
        assertEquals(90, decayCounter(100, 0.1, 1))
    }

    @Test
    fun `missed periods compound`() {
        assertEquals(34, decayCounter(100, 0.1, 10))
        assertEquals(0, decayCounter(100, 0.5, 1000))
    }

    private fun evalSimple(expr: String): Double {
        val e = expr.trim()

        return when {
            e.toDoubleOrNull() != null -> e.toDouble()
            " * " in e -> e.split(" * ").map { it.toDouble() }.reduce(Double::times)
            " - " in e -> e.split(" - ").map { it.toDouble() }.reduce(Double::minus)
            else -> Double.NaN
        }
    }
}
