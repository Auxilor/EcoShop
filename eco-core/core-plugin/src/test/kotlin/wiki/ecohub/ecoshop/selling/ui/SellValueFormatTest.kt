package wiki.ecohub.ecoshop.selling.ui

import wiki.ecohub.ecoshop.selling.model.SellTotals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class SellValueFormatTest {
    @Test
    fun `per type format, fallback`() {
        val totals = SellTotals(3, mapOf("eco:economy" to 1500.0, "eco:item-7" to 6.0))
        val formats = mapOf("eco:economy" to "$%value_commas%")
        val rendered = renderValues(totals) { formats[it] }

        assertEquals(2, rendered.size)
        assertTrue(rendered[0].startsWith("$1,500"), rendered[0])
        assertTrue(rendered[1].startsWith("6"), rendered[1])
        assertFalse(rendered[1].contains("$"))
    }
}
