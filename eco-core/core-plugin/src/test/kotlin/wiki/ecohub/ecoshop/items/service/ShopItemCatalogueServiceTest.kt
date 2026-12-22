package wiki.ecohub.ecoshop.items.service

import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.bukkit.OfflinePlayer
import org.bukkit.inventory.ItemStack
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test

class ShopItemCatalogueServiceTest {
    private val player = mockk<OfflinePlayer>()

    private val stack = mockk<ItemStack>()

    private val bought = mockk<ItemCounter>(relaxed = true) {
        every { total(player) } returns 4
        every { global() } returns 40
    }

    private val sold = mockk<ItemCounter>(relaxed = true) {
        every { total(player) } returns 2
        every { global() } returns 20
    }

    private val diamond = mockk<ShopItem> {
        every { id } returns "diamond"
        every { bought } returns this@ShopItemCatalogueServiceTest.bought
        every { sold } returns this@ShopItemCatalogueServiceTest.sold
    }

    private val items = mockk<ShopItemService> {
        every { find("diamond") } returns diamond
        every { byStack(stack) } returns diamond
    }

    private val catalogue = ShopItemCatalogueService(items)

    @Test
    fun `finds item by stack`() {
        assertSame(diamond, catalogue.getItem(stack))
        assertSame(diamond, catalogue.getItem("diamond"))
    }

    @Test
    fun `reads player counts`() {
        assertEquals(4, catalogue.getTimesBought(player, diamond))
        assertEquals(2, catalogue.getTimesSold(player, diamond))
    }

    @Test
    fun `reads global counts`() {
        assertEquals(40, catalogue.getGlobalTimesBought(diamond))
        assertEquals(20, catalogue.getGlobalTimesSold(diamond))
    }

    @Test
    fun `resets player counts`() {
        catalogue.resetTimesBought(player, diamond)
        catalogue.resetTimesSold(player, diamond)
        verify { bought.resetPlayer(player) }
        verify { sold.resetPlayer(player) }
    }
}
