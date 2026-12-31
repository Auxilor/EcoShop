package wiki.ecohub.ecoshop.items.service

import wiki.ecohub.ecoshop.api.item.BuyStatus
import wiki.ecohub.ecoshop.api.item.BuyType
import wiki.ecohub.ecoshop.api.item.SellStatus
import wiki.ecohub.ecoshop.api.sell.SellSource
import wiki.ecohub.ecoshop.selling.service.SellResult
import wiki.ecohub.ecoshop.selling.service.SellService
import wiki.ecohub.ecoshop.selling.ui.SellMessages
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.PlayerInventory
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ShopTradingServiceTest {
    private val player = mockk<Player>(relaxed = true) {
        every { inventory } returns mockk<PlayerInventory>(relaxed = true)
    }

    private val diamond: ShopItem = mockk { every { id } returns "diamond" }

    private val unloaded: ShopItem = mockk { every { id } returns "stone" }

    private val items = ShopItemService().apply { register(diamond) }

    private val buyService = mockk<BuyService>(relaxed = true)

    private val buying = ShopBuyingService(items, buyService)

    private val selling = mockk<SellService>()

    private val messages = mockk<SellMessages>(relaxed = true)

    private var opened: Player? = null

    private val itemSales = mockk<ItemSales>()

    private val sales = ShopSellingService(items, itemSales, SellingParts(selling, messages) { opened = it })

    @Test
    fun `unloaded item cannot be bought`() {
        assertEquals(BuyStatus.CANNOT_BUY, buying.getBuyStatus(player, unloaded, 1, BuyType.NORMAL))
        assertFalse(buying.buy(player, unloaded, 1, BuyType.NORMAL))
    }

    @Test
    fun `denied buy changes nothing`() {
        every { buyService.status(diamond, player, 1, BuyType.NORMAL) } returns BuyStatus.CANNOT_AFFORD
        assertFalse(buying.buy(player, diamond, 1, BuyType.NORMAL))
        verify(exactly = 0) { buyService.buy(any(), any()) }
    }

    @Test
    fun `allowed buy places order`() {
        every { buyService.status(diamond, player, 2, BuyType.ALT) } returns BuyStatus.ALLOW
        val order = slot<BuyOrder>()
        assertTrue(buying.buy(player, diamond, 2, BuyType.ALT))
        verify { buyService.buy(player, capture(order)) }
        assertEquals(BuyOrder(item = diamond, type = BuyType.ALT, amount = 2), order.captured)
    }

    @Test
    fun `unloaded item cannot be sold`() {
        assertEquals(SellStatus.CANNOT_SELL, sales.getSellStatus(player, unloaded, 1))
        assertEquals(0, sales.sellItem(player, unloaded, 1))
    }

    @Test
    fun `inventory sale messages`() {
        val result = mockk<SellResult> { every { soldUnits } returns 3 }
        every { selling.sell(any(), any(), any()) } returns result
        assertEquals(3, sales.sellInventory(player, SellSource.COMMAND))
        verify { messages.soldMultiple(player, result) }
    }

    @Test
    fun `empty sale sends nothing`() {
        val result = mockk<SellResult> { every { soldUnits } returns 0 }
        every { selling.sell(any(), any(), any()) } returns result
        assertEquals(0, sales.sellInventory(player, SellSource.COMMAND))
        verify(exactly = 0) { messages.soldMultiple(any(), any()) }
    }

    @Test
    fun `stack sales use item sales`() {
        val stack = mockk<ItemStack>()
        every { itemSales.isSellable(stack, player) } returns true
        every { itemSales.sellStack(stack, player) } returns true
        assertTrue(sales.isSellable(player, stack))
        assertTrue(sales.sellStack(player, stack))
    }

    @Test
    fun `sell menu opens`() {
        sales.openSellMenu(player)
        assertEquals(player, opened)
    }
}
