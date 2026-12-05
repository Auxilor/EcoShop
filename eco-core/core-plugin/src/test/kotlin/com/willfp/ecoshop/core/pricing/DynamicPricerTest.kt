package com.willfp.ecoshop.core.pricing

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class DynamicPricerTest {
    private val warnings = mutableListOf<String>()

    private val pricer = DynamicPricer(::evalSimple, warnings::add)

    @Test
    fun `disabled config returns base`() {
        val cfg = PriceDynamicConfig(false, 2.0, 0.5, "%base_price% * 2")
        assertEquals(10.0, pricer.value(cfg, 10.0, 0, 100, "x"))
    }

    @Test
    fun `null config returns base`() {
        assertEquals(10.0, pricer.value(null, 10.0, 0, 0, "x"))
        assertEquals(1.0, pricer.factor(null, 10.0, 0, 0, "x"))
    }

    @Test
    fun `formula substitutes counters`() {
        val cfg = PriceDynamicConfig(true, 2.0, 0.1, "%base_price% - %sells%")
        assertEquals(7.0, pricer.value(cfg, 10.0, 0, 3, "x"))
    }

    @Test
    fun `result clamps to max decrease`() {
        val cfg = PriceDynamicConfig(true, 2.0, 0.5, "%base_price% - %sells%")
        assertEquals(5.0, pricer.value(cfg, 10.0, 0, 9, "x"))
    }

    @Test
    fun `result rounds to two decimals`() {
        val cfg = PriceDynamicConfig(true, 2.0, 0.0, "%base_price% * 0.33333")
        assertEquals(3.33, pricer.value(cfg, 10.0, 0, 0, "x"))
    }

    @Test
    fun `zero result warns once`() {
        val cfg = PriceDynamicConfig(true, 2.0, 0.0, "%base_price% * 0")
        assertEquals(10.0, pricer.value(cfg, 10.0, 0, 0, "item"))
        assertEquals(10.0, pricer.value(cfg, 10.0, 0, 0, "item"))
        assertEquals(1, warnings.size)
    }

    @Test
    fun `factor is value over base`() {
        val cfg = PriceDynamicConfig(true, 2.0, 0.1, "%base_price% - %sells%")
        assertEquals(0.8, pricer.factor(cfg, 10.0, 0, 2, "x"), 1e-9)
        assertEquals(1.0, pricer.factor(cfg, 0.0, 0, 2, "x"))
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
        e.toDoubleOrNull()?.let { return it }
        if (" * " in e) return e.split(" * ").map { it.toDouble() }.reduce(Double::times)
        if (" - " in e) return e.split(" - ").map { it.toDouble() }.reduce(Double::minus)
        return Double.NaN
    }
}
