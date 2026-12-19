package wiki.ecohub.ecoshop.categories.service

import wiki.ecohub.ecoshop.items.service.ShopItem
import wiki.ecohub.ecoshop.rotation.model.CategoryRotationState
import wiki.ecohub.ecoshop.rotation.service.RotationScheduler
import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import wiki.ecohub.config.Config

class ShopCategoryTest {
    private fun item(itemId: String): ShopItem = mockk { every { id } returns itemId }

    private val diamond = item("diamond")

    private val emerald = item("emerald")

    private fun category(scheduler: RotationScheduler?) =
        ShopCategory("minerals", mockk<Config>(relaxed = true), listOf(diamond, emerald), mockk(), scheduler)

    @Test
    fun `active items follow slots`() {
        val scheduler = mockk<RotationScheduler> {
            every { state } returns CategoryRotationState("minerals", listOf("emerald", "", "diamond"), 0L)
        }
        val category = category(scheduler)

        assertTrue(category.isRotating)
        assertEquals(listOf(emerald, diamond), category.activeRotatingItems)
    }

    @Test
    fun `fixed category has none`() {
        val category = category(null)

        assertFalse(category.isRotating)
        assertTrue(category.activeRotatingItems.isEmpty())
    }
}
