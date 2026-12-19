package wiki.ecohub.ecoshop.api.item

import org.bukkit.OfflinePlayer
import org.bukkit.inventory.ItemStack

/** Every loaded shop item, and the buy and sell counts that limits are checked against. */
interface ShopItemsManager {
    /** Every loaded shop item, sorted by id. */
    fun getItems(): Collection<ShopItem>

    /** The loaded shop item with [id], or null when there is none. */
    fun getItem(id: String): ShopItem?

    /** The shop item whose item [itemStack] matches, or null when it matches none. */
    fun getItem(itemStack: ItemStack): ShopItem?

    /** How many times [player] has bought [item], 0 when the item is not loaded. */
    fun getTimesBought(player: OfflinePlayer, item: ShopItem): Int

    /** How many of [item] [player] has sold, 0 when the item is not loaded. */
    fun getTimesSold(player: OfflinePlayer, item: ShopItem): Int

    /** How many times the whole server has bought [item]. */
    fun getGlobalTimesBought(item: ShopItem): Int

    /** How many of [item] the whole server has sold. */
    fun getGlobalTimesSold(item: ShopItem): Int

    /** Resets how many times [player] has bought [item], as `/ecoshop resetbuys` does. */
    fun resetTimesBought(player: OfflinePlayer, item: ShopItem)

    /** Resets how many of [item] [player] has sold, as `/ecoshop resetsells` does. */
    fun resetTimesSold(player: OfflinePlayer, item: ShopItem)
}
