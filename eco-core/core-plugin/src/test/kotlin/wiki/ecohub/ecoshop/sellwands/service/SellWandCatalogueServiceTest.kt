package wiki.ecohub.ecoshop.sellwands.service

import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.bukkit.inventory.ItemStack
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class SellWandCatalogueServiceTest {
    private val stack = mockk<ItemStack>()

    private val wand = mockk<SellWand> { every { id } returns "basic" }

    private val wandItem = mockk<WandItem>(relaxed = true)

    private val wands = mockk<SellWandService> {
        every { items } returns wandItem
        every { find("basic") } returns wand
        every { find("gone") } returns null
        every { all() } returns listOf(wand)
    }

    private val catalogue = SellWandCatalogueService(wands)

    @Test
    fun `lists and finds wands`() {
        every { wands.wandOf(stack) } returns wand
        assertEquals(listOf(wand), catalogue.getWands())
        assertSame(wand, catalogue.getWand("basic"))
        assertSame(wand, catalogue.getWand(stack))
    }

    @Test
    fun `reads uses left`() {
        every { wandItem.usesOf(stack) } returns 7
        assertEquals(7, catalogue.getUsesLeft(stack))
    }

    @Test
    fun `non wand keeps its uses`() {
        every { wands.wandOf(stack) } returns null
        assertFalse(catalogue.setUsesLeft(stack, 5))
        verify(exactly = 0) { wandItem.setUses(any(), any(), any()) }
    }

    @Test
    fun `wand uses are written`() {
        every { wands.wandOf(stack) } returns wand
        assertTrue(catalogue.setUsesLeft(stack, 5))
        verify { wandItem.setUses(stack, wand, 5) }
    }

    @Test
    fun `unloaded type makes no item`() {
        val gone = mockk<SellWand> { every { id } returns "gone" }
        assertNull(catalogue.createItem(gone))
    }
}
