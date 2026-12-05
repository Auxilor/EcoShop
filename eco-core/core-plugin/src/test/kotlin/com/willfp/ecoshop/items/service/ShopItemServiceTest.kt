package com.willfp.ecoshop.items.service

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

    @Test
    fun `api finds items by id`() {
        assertSame(diamond, service.getItem("diamond"))
        assertNull(service.getItem("stone"))
    }

    @Test
    fun `api lists items sorted by id`() {
        assertEquals(listOf("diamond", "emerald"), service.getItems().map { it.id })
    }

    @Test
    fun `clear drops every item`() {
        service.clear()
        assertNull(service.find("diamond"))
    }
}
