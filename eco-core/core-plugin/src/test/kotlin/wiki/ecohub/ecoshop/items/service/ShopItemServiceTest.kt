package wiki.ecohub.ecoshop.items.service

import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test

class ShopItemServiceTest {
    private fun item(itemId: String): ShopItem = mockk { every { id } returns itemId }

    private val diamond = item("diamond")

    private val service = ShopItemService().apply {
        register(item("emerald"))
        register(diamond)
    }

    private val catalogue = ShopItemCatalogueService(service)

    @Test
    fun `api finds items by id`() {
        assertSame(diamond, catalogue.getItem("diamond"))
        assertNull(catalogue.getItem("stone"))
    }

    @Test
    fun `api lists items sorted by id`() {
        assertEquals(listOf("diamond", "emerald"), catalogue.getItems().map { it.id })
    }

    @Test
    fun `clear drops every item`() {
        service.clear()
        assertNull(service.find("diamond"))
    }

    @Test
    fun `unloaded item counts zero`() {
        val unloaded = item("stone")
        assertEquals(0, catalogue.getTimesBought(mockk(), unloaded))
        assertEquals(0, catalogue.getGlobalTimesSold(unloaded))
    }
}
