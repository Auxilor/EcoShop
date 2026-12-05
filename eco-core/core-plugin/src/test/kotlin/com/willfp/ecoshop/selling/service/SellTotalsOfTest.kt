package com.willfp.ecoshop.selling.service

import com.willfp.ecoshop.selling.model.SellTotals
import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import wiki.ecohub.core.price.ConfiguredPrice

class SellTotalsOfTest {
    private fun candidate(type: String): SellCandidate = testCandidate(type).also { candidate ->
        val price = mockk<ConfiguredPrice> { every { getIdentifier() } returns type }
        every { candidate.sellPrice } returns price
    }

    @Test
    fun `result groups by price type`() {
        val money = candidate("eco:economy")
        val gems = candidate("eco:item-7")
        val result = SellResult(
            listOf(
                PaidLine(money, 5, 5.0, 50.0, 50.0),
                PaidLine(gems, 2, 2.0, null, 6.0),
                PaidLine(money, 1, 1.0, 10.0, 10.0)
            ),
            emptyList(), emptyList()
        )
        assertEquals(SellTotals(8, mapOf("eco:economy" to 60.0, "eco:item-7" to 6.0)), result.totals())
    }

    @Test
    fun `quote is base times multiplier`() {
        val money = candidate("eco:economy")
        val request = mockk<SellRequest>()
        val quote = SellQuote(request, listOf(QuoteLine(money, emptyList(), 4, 10.0, 4.0, 40.0)), emptyList())
        assertEquals(SellTotals(4, mapOf("eco:economy" to 40.0)), quote.totals())
    }
}
