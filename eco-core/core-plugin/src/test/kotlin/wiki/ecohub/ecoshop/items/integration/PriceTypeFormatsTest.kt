package wiki.ecohub.ecoshop.items.integration

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

private const val OLD = "com.willfp.ecobits.currencies.PriceFactoryCurrency\$PriceCurrency"

class PriceTypeFormatsTest {
    private val sold = sequenceOf("eco:economy", "ecobits:gems", "ecobits:bits", "eco:combined:ecobits:bits,eco:xp")

    @Test
    fun `old type is first currency`() {
        assertEquals("ecobits:gems", currentPriceType(OLD, sold))
    }

    @Test
    fun `old type in a combined price`() {
        assertEquals("eco:combined:ecobits:bits,eco:xp", currentPriceType("eco:combined:$OLD,eco:xp", sold))
    }

    @Test
    fun `other types stay`() {
        assertEquals("ecobits:bits", currentPriceType("ecobits:bits", sold))
        assertEquals("eco:economy", currentPriceType("eco:economy", sold))
        assertEquals(OLD, currentPriceType(OLD, sequenceOf("eco:economy")))
    }
}
