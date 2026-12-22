package wiki.ecohub.ecoshop.items.service

import wiki.ecohub.ecoshop.api.item.ShopItem as ApiShopItem
import wiki.ecohub.ecoshop.api.item.ShopItemsManager
import org.bukkit.OfflinePlayer
import org.bukkit.inventory.ItemStack

/** The API's view of the loaded shop items and their counters. */
class ShopItemCatalogueService(
    private val items: ShopItemService
) : ShopItemsManager {
    override fun getItems(): Collection<ShopItem> = items.all().sortedBy { it.id }

    override fun getItem(id: String): ShopItem? = items.find(id)

    override fun getItem(itemStack: ItemStack): ShopItem? = items.byStack(itemStack)

    override fun getTimesBought(player: OfflinePlayer, item: ApiShopItem): Int =
        items.find(item.id)?.run { bought.total(player) } ?: 0

    override fun getTimesSold(player: OfflinePlayer, item: ApiShopItem): Int =
        items.find(item.id)?.run { sold.total(player) } ?: 0

    override fun getGlobalTimesBought(item: ApiShopItem): Int = items.find(item.id)?.run { bought.global() } ?: 0

    override fun getGlobalTimesSold(item: ApiShopItem): Int = items.find(item.id)?.run { sold.global() } ?: 0

    override fun resetTimesBought(player: OfflinePlayer, item: ApiShopItem) {
        items.find(item.id)?.run { bought.resetPlayer(player) }
    }

    override fun resetTimesSold(player: OfflinePlayer, item: ApiShopItem) {
        items.find(item.id)?.run { sold.resetPlayer(player) }
    }
}
