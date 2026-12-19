package wiki.ecohub.ecoshop.items.service

import wiki.ecohub.ecoshop.api.item.SellStatus
import wiki.ecohub.ecoshop.api.item.ShopItem as ApiShopItem
import wiki.ecohub.ecoshop.api.sell.SellSource
import wiki.ecohub.ecoshop.api.sell.SellingManager
import wiki.ecohub.ecoshop.selling.service.SellRequest
import wiki.ecohub.ecoshop.selling.service.SellService
import wiki.ecohub.ecoshop.selling.service.Seller
import wiki.ecohub.ecoshop.selling.service.playerStorageTarget
import wiki.ecohub.ecoshop.selling.ui.SellMessages
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack

/** What selling to the shop needs that is not a shop item. */
class SellingParts(
    val selling: SellService,
    val messages: SellMessages,
    val openMenu: (Player) -> Unit
)

/** The API's way to sell to the shop, as the sell menus and `/sell` do. */
class ShopSellingService(
    private val items: ShopItemService,
    private val sales: ItemSales,
    private val parts: SellingParts
) : SellingManager {
    override fun getSellStatus(player: Player, item: ApiShopItem, amount: Int): SellStatus {
        val shopItem = items.find(item.id) ?: return SellStatus.CANNOT_SELL
        return sales.currentStatus(shopItem, player, amount)
    }

    override fun isSellable(player: Player, itemStack: ItemStack): Boolean = sales.isSellable(itemStack, player)

    override fun sellItem(player: Player, item: ApiShopItem, amount: Int): Int {
        val shopItem = items.find(item.id) ?: return 0
        return sales.sell(shopItem, player, amount).soldUnits
    }

    override fun sellStack(player: Player, itemStack: ItemStack): Boolean = sales.sellStack(itemStack, player)

    override fun sellInventory(player: Player, source: SellSource): Int {
        val request = SellRequest(Seller.Online(player), source, playerStorageTarget(player))
        val result = parts.selling.sell(request)
        if (result.soldUnits > 0) {
            parts.messages.soldMultiple(player, result)
        }
        return result.soldUnits
    }

    override fun openSellMenu(player: Player) {
        parts.openMenu(player)
    }
}
