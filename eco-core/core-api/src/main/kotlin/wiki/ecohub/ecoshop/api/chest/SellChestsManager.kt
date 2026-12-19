package wiki.ecohub.ecoshop.api.chest

import org.bukkit.OfflinePlayer
import org.bukkit.block.Block
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack

/** Sell chest types, chest items and the sell chests players have placed. */
interface SellChestsManager {
    /** Every loaded sell chest type, sorted by id. */
    fun getTypes(): Collection<SellChestType>

    /** The loaded sell chest type with [id], or null when there is none. */
    fun getType(id: String): SellChestType?

    /** The type [itemStack] is the chest item of, or null when it is not one of a loaded type. */
    fun getType(itemStack: ItemStack): SellChestType?

    /** The type of the placed sell chest at [block], or null when there is none in a loaded chunk. */
    fun getType(block: Block): SellChestType?

    /** A new chest item of [type], as `/ecoshop givesellchest` makes; null when the type is not loaded. */
    fun createItem(type: SellChestType): ItemStack?

    /** How many sell chests [player] has placed. */
    fun getPlacedCount(player: OfflinePlayer): Int

    /** How many sell chests [player] may place; below 0 means unlimited. */
    fun getLimit(player: Player): Int
}
