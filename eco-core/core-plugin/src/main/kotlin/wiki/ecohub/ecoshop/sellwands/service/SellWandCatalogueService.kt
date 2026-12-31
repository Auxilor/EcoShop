package wiki.ecohub.ecoshop.sellwands.service

import wiki.ecohub.ecoshop.api.wand.SellWand as ApiSellWand
import wiki.ecohub.ecoshop.api.wand.SellWandsManager
import org.bukkit.inventory.ItemStack

/** The API's view of the loaded wand types and wand items. */
class SellWandCatalogueService(
    private val wands: SellWandService
) : SellWandsManager {
    override fun getWands(): Collection<SellWand> = wands.all()

    override fun getWand(id: String): SellWand? = wands.find(id)

    override fun getWand(itemStack: ItemStack): SellWand? = wands.wandOf(itemStack)

    override fun createItem(wand: ApiSellWand): ItemStack? = wands.find(wand.id)?.let { wands.items.create(it) }

    override fun getUsesLeft(itemStack: ItemStack): Int = wands.items.usesOf(itemStack)

    override fun setUsesLeft(itemStack: ItemStack, uses: Int): Boolean {
        val wand = wands.wandOf(itemStack) ?: return false
        wands.items.setUses(itemStack, wand, uses)
        return true
    }
}
