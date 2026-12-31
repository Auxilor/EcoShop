package wiki.ecohub.ecoshop.selling.model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class SellTotalsTest {
    @Test
    fun `plus merges totals`() {
        val a = SellTotals(3, mapOf("eco:economy" to 10.0))
        val b = SellTotals(2, mapOf("eco:economy" to 5.0, "eco:item-1" to 4.0))
        assertEquals(SellTotals(5, mapOf("eco:economy" to 15.0, "eco:item-1" to 4.0)), a + b)
    }

    @Test
    fun `renamed types add up`() {
        val totals = SellTotals(4, mapOf("old" to 10.0, "new" to 5.0, "other" to 1.0))
        val renamed = totals.renameTypes { if (it == "old") "new" else it }

        assertEquals(SellTotals(4, mapOf("new" to 15.0, "other" to 1.0)), renamed)
    }

    @Test
    fun `encode and decode round trip`() {
        val totals = SellTotals(1234, mapOf("eco:economy" to 99.5, "weird;type=x" to 2.0))
        assertEquals(totals, SellTotals.decode(totals.encode()))
    }

    @Test
    fun `decode tolerates bad input`() {
        assertTrue(SellTotals.decode(null).isEmpty)
        assertTrue(SellTotals.decode("").isEmpty)
        assertTrue(SellTotals.decode("nonsense").isEmpty)
        assertEquals(SellTotals(4, mapOf("eco:economy" to 1.0)), SellTotals.decode("4;eco%3Aeconomy=1.0;broken;x=y"))
    }
}
