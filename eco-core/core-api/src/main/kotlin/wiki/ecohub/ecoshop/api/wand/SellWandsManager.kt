package wiki.ecohub.ecoshop.api.wand

import org.bukkit.inventory.ItemStack

/** Sell wand types and wand items. */
interface SellWandsManager {
    /** Every loaded wand type, sorted by id. */
    fun getWands(): Collection<SellWand>

    /** The loaded wand type with [id], or null when there is none. */
    fun getWand(id: String): SellWand?

    /** The wand type [itemStack] is a wand of, or null when it is not a wand of a loaded type. */
    fun getWand(itemStack: ItemStack): SellWand?

    /** A new wand of [wand] with full uses, as `/ecoshop givewand` makes; null when the type is not loaded. */
    fun createItem(wand: SellWand): ItemStack?

    /** The uses [itemStack] has left; below 0 means unlimited or not a wand. */
    fun getUsesLeft(itemStack: ItemStack): Int

    /**
     * Sets the uses [itemStack] has left; below 0 means unlimited.
     *
     * @return False, with nothing changed, when it is not a wand of a loaded type.
     */
    fun setUsesLeft(itemStack: ItemStack, uses: Int): Boolean
}
