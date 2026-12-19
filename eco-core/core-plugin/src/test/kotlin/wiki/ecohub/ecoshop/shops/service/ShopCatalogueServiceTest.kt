package wiki.ecohub.ecoshop.shops.service

import wiki.ecohub.ecoshop.categories.service.ShopCategory
import wiki.ecohub.ecoshop.rotation.service.RotationScheduler
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.bukkit.entity.Player
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ShopCatalogueServiceTest {
    private val player = mockk<Player>()

    private val rotationScheduler = mockk<RotationScheduler>(relaxed = true)

    private val rotating = mockk<ShopCategory> {
        every { id } returns "minerals"
        every { scheduler } returns rotationScheduler
    }

    private val fixed = mockk<ShopCategory> {
        every { id } returns "blocks"
        every { scheduler } returns null
    }

    private val main = mockk<Shop> { every { id } returns "main" }

    private val shops = mockk<ShopService>(relaxed = true) {
        every { find("main") } returns main
        every { find("missing") } returns null
        every { categories.find("minerals") } returns rotating
        every { categories.find("blocks") } returns fixed
        every { categories.find("missing") } returns null
        every { all() } returns listOf(main)
        every { categories.all() } returns listOf(fixed, rotating)
    }

    private val catalogue = ShopCatalogueService(shops)

    @Test
    fun `lists and finds shops`() {
        assertEquals(listOf(main), catalogue.getShops())
        assertSame(main, catalogue.getShop("main"))
    }

    @Test
    fun `lists and finds categories`() {
        assertEquals(listOf(fixed, rotating), catalogue.getCategories())
        assertSame(fixed, catalogue.getCategory("blocks"))
    }

    @Test
    fun `rotate forces the scheduler`() {
        assertTrue(catalogue.rotate(rotating))
        verify { rotationScheduler.forceRotate() }
    }

    @Test
    fun `fixed category cannot rotate`() {
        assertFalse(catalogue.rotate(fixed))
    }

    @Test
    fun `unloaded shop does not open`() {
        val missing = mockk<Shop> { every { id } returns "missing" }
        assertFalse(catalogue.openShop(player, missing))
        assertFalse(catalogue.openCategory(player, rotating, missing))
    }

    @Test
    fun `category opens from shop`() {
        every { shops.open(player, main, rotating) } returns true
        assertTrue(catalogue.openCategory(player, rotating, main))
    }
}
