package com.willfp.ecoshop.util

import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.ItemMeta
import org.junit.jupiter.api.Test

@Suppress("DEPRECATION")
class ItemNamesTest {
    private fun stack(named: Boolean): Pair<ItemStack, ItemMeta> {
        val meta = mockk<ItemMeta>(relaxed = true)
        every { meta.hasDisplayName() } returns named
        val stack = mockk<ItemStack>(relaxed = true)
        every { stack.itemMeta } returns meta
        return stack to meta
    }

    @Test
    fun `name key names the item`() {
        val (stack, meta) = stack(named = false)
        stack.withDefaultName("Sell Wand")
        verify { meta.setDisplayName("Sell Wand") }
        verify { stack.itemMeta = meta }
    }

    @Test
    fun `inline name is kept`() {
        val (stack, meta) = stack(named = true)
        stack.withDefaultName("Sell Wand")
        verify(exactly = 0) { meta.setDisplayName(any<String>()) }
    }

    @Test
    fun `no name key keeps the item`() {
        val (stack, meta) = stack(named = false)
        stack.withDefaultName(null)
        verify(exactly = 0) { meta.setDisplayName(any<String>()) }
    }
}
