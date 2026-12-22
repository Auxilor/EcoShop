package wiki.ecohub.ecoshop.selling.service

import wiki.ecohub.ecoshop.api.sell.SellSource
import wiki.ecohub.ecoshop.core.pricing.DynamicPricer
import wiki.ecohub.ecoshop.core.pricing.PriceDynamicConfig
import wiki.ecohub.ecoshop.fakeStack
import wiki.ecohub.ecoshop.selling.model.SellBypass
import io.mockk.mockk
import org.bukkit.entity.Player
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class ChunkedPricingTest {
    private val baseMinusSells = PriceDynamicConfig(
        enabled = true,
        maxIncrease = 2.0,
        maxDecrease = 0.0,
        formula = "%base_price% - %sells%"
    )
    private val seller = Seller.Online(mockk<Player>(relaxed = true))

    private val pricer = DynamicPricer({ expr ->
        val (a, b) = expr.split(" - ").map { it.toDouble() }
        a - b
    }, {})

    private fun multiplierFor(chunk: Int, units: Int, startSells: Int = 0): Double {
        val c = testCandidate(
            "diamond",
            CandidateSpec(base = 100.0, dynamic = baseMinusSells, dynamicSells = startSells)
        )
        val s = fakeStack(units)
        val q = SellQuoter(pricer, resolve = { c }, chunkSize = { chunk })
            .quote(SellRequest(seller, SellSource.COMMAND, ListTarget(listOf(s))))
        return q.lines.single().priceMultiplier
    }

    @Test
    fun `chunk of one prices per unit`() {
        assertEquals(1.0 + 0.99 + 0.98 + 0.97, multiplierFor(chunk = 1, units = 4), 1e-9)
    }

    @Test
    fun `chunk of two reprices`() {
        assertEquals(2 * 1.0 + 2 * 0.98, multiplierFor(chunk = 2, units = 4), 1e-9)
    }

    @Test
    fun `big chunk matches single read`() {
        assertEquals(4.0, multiplierFor(chunk = 64, units = 4), 1e-9)
    }

    @Test
    fun `starting counter is respected`() {
        assertEquals(2 * 0.9, multiplierFor(chunk = 64, units = 2, startSells = 10), 1e-9)
    }

    @Test
    fun `bypass dynamic pays flat base`() {
        val c = testCandidate("diamond", CandidateSpec(base = 100.0, dynamic = baseMinusSells, dynamicSells = 10))
        val s = fakeStack(4)
        val q = SellQuoter(pricer, resolve = { c }, chunkSize = { 1 })
            .quote(SellRequest(
                seller,
                SellSource.COMMAND,
                ListTarget(listOf(s)),
                bypass = SellBypass(dynamicPricing = true)
            ))
        assertEquals(4.0, q.lines.single().priceMultiplier, 1e-9)
    }

    @Test
    fun `chunk below one acts as one`() {
        assertEquals(multiplierFor(chunk = 1, units = 3), multiplierFor(chunk = 0, units = 3), 1e-9)
    }
}
