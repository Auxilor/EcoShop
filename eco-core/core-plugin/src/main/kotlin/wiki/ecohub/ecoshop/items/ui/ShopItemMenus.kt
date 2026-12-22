package wiki.ecohub.ecoshop.items.ui

import wiki.ecohub.ecoshop.api.item.BuyType
import wiki.ecohub.ecoshop.items.service.ShopItem
import java.util.concurrent.ConcurrentHashMap

/** The slot and menus of each shop item, built the first time they are needed. */
class ShopItemMenus(
    private val context: ItemMenuContext
) {
    private val slots = ConcurrentHashMap<ShopItem, ShopItemSlot>()

    private val buyMenus = ConcurrentHashMap<Pair<ShopItem, BuyType>, BuyMenu>()

    private val sellMenus = ConcurrentHashMap<ShopItem, SellMenu>()

    /** The slot [item] shows in its category's menu. */
    fun slot(item: ShopItem): ShopItemSlot = slots.computeIfAbsent(item) { ShopItemSlot(it, context, this) }

    fun buyMenu(item: ShopItem, buyType: BuyType): BuyMenu =
        buyMenus.computeIfAbsent(item to buyType) { BuyMenu(item, buyType, context) }

    fun sellMenu(item: ShopItem): SellMenu = sellMenus.computeIfAbsent(item) { SellMenu(it, context) }

    /** Drops every built menu, for items that no longer exist after a reload. */
    fun clear() {
        slots.clear()
        buyMenus.clear()
        sellMenus.clear()
    }
}
