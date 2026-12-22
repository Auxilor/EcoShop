package wiki.ecohub.ecoshop.categories.service

import wiki.ecohub.ecoshop.api.event.EcoShopCategoryRotateEvent
import io.mockk.mockk
import org.bukkit.event.Event
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test

class CategoryRotationsTest {
    @Test
    fun `event fires before redraw`() {
        val category = mockk<ShopCategory>()
        val calls = mutableListOf<Any>()
        val rotations = CategoryRotations(
            events = { event: Event ->
                calls += event
                true
            },
            redraw = { calls += it }
        )

        rotations.onRotated(category)

        assertEquals(2, calls.size)
        assertSame(category, (calls[0] as EcoShopCategoryRotateEvent).category)
        assertSame(category, calls[1])
    }
}
