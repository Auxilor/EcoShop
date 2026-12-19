package wiki.ecohub.ecoshop.sellwands.service

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class WandItemTest {
    @Test
    fun `infinite uses never decrease`() {
        assertEquals(-1, nextWandUses(-1))
    }

    @Test
    fun `finite uses floor at zero`() {
        assertEquals(4, nextWandUses(5))
        assertEquals(0, nextWandUses(1))
        assertEquals(0, nextWandUses(0))
    }

    @Test
    fun `lore placeholders render`() {
        val lore = renderWandLore(
            template = listOf("Uses: %uses%/%max_uses%", "x%multiplier%"),
            values = WandLoreValues(uses = 3, maxUses = 10, multiplier = 1.5)
        )
        assertEquals(listOf("Uses: 3/10", "x1.5"), lore)
    }

    @Test
    fun `infinite uses render symbol`() {
        assertEquals(listOf("∞/∞"), renderWandLore(
                template = listOf("%uses%/%max_uses%"),
                values = WandLoreValues(uses = -1, maxUses = -1, multiplier = 1.0),
                infinite = "∞"
            ))
    }

    @Test
    fun `sold stat placeholders render`() {
        val lore = renderWandLore(
            template = listOf("Sold %sold_items% for %sold_value%"),
            values = WandLoreValues(uses = 1, maxUses = 1, multiplier = 1.0, soldItems = 12_345, soldValue = "$99")
        )
        assertEquals(listOf("Sold 12,345 for $99"), lore)
    }
}
