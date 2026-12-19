package wiki.ecohub.ecoshop.rotation.ui

import wiki.ecohub.ecoshop.items.service.ShopItemService
import wiki.ecohub.ecoshop.items.ui.ShopItemMenus
import wiki.ecohub.ecoshop.rotation.model.CategoryRotationState
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.modules.menus.menu.Menu
import wiki.ecohub.modules.menus.slot.Slot

/** An `r` slot showing whichever shop item is rotated into it now. */
class RotationSlot(
    private val slotIndex: Int,
    private val items: ShopItemService,
    private val menus: ShopItemMenus,
    private val getState: () -> CategoryRotationState
) : Slot {
    private val airSlot = Slot.builder(ItemStack(Material.AIR)).build()

    private fun currentSlot(): Slot {
        val itemId = getState().activeItems.getOrNull(slotIndex)
            ?.takeIf { it.isNotEmpty() }
            ?: return airSlot
        return items.find(itemId)?.let { menus.slot(it) } ?: airSlot
    }

    override fun getItemStack(player: Player): ItemStack =
        currentSlot().getItemStack(player)

    override fun getActionableSlot(player: Player, menu: Menu): Slot =
        currentSlot().getActionableSlot(player, menu)
}
