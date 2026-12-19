package wiki.ecohub.ecoshop.sellchests.service

import wiki.ecohub.ecoshop.sellchests.model.ChestKey
import wiki.ecohub.ecoshop.sellchests.model.IndexedChest
import io.mockk.every
import io.mockk.mockk
import org.bukkit.block.Block
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test
import java.util.UUID

class SellChestCatalogueServiceTest {
    private val block = mockk<Block>()

    private val type = mockk<SellChestType> { every { id } returns "basic" }

    private val chestIndex = mockk<SellChestIndex>()

    private val player = mockk<Player>()

    private val stack = mockk<ItemStack>()

    private val chestStack = mockk<ItemStack>()

    private val chestItem = mockk<SellChestItem> { every { create(type) } returns chestStack }

    private val chestLimits = mockk<SellChestLimits> {
        every { count(player) } returns 2
        every { limitFor(player) } returns 5
    }

    private val chests = mockk<SellChestService> {
        every { index } returns chestIndex
        every { items } returns chestItem
        every { limits } returns chestLimits
        every { find("basic") } returns type
        every { all() } returns listOf(type)
        every { typeOf(stack) } returns type
    }

    private val catalogue = SellChestCatalogueService(chests)

    @Test
    fun `lists and finds types`() {
        assertEquals(listOf(type), catalogue.getTypes())
        assertSame(type, catalogue.getType("basic"))
        assertSame(type, catalogue.getType(stack))
    }

    @Test
    fun `creates chest items`() {
        assertSame(chestStack, catalogue.createItem(type))
    }

    @Test
    fun `reads placed count and limit`() {
        assertEquals(2, catalogue.getPlacedCount(player))
        assertEquals(5, catalogue.getLimit(player))
    }

    @Test
    fun `placed chest has its type`() {
        val key = ChestKey(world = UUID.randomUUID(), x = 0, y = 0, z = 0)
        every { chestIndex.get(block) } returns IndexedChest(key, "basic", UUID.randomUUID())
        assertSame(type, catalogue.getType(block))
    }

    @Test
    fun `plain block has no type`() {
        every { chestIndex.get(block) } returns null
        assertNull(catalogue.getType(block))
    }
}
