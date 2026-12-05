package com.willfp.ecoshop.items.service

import com.willfp.ecoshop.api.buy.BuyingManager
import com.willfp.ecoshop.api.item.BuyStatus
import com.willfp.ecoshop.api.item.BuyType
import com.willfp.ecoshop.api.item.ShopItem as ApiShopItem
import org.bukkit.entity.Player

/** The API's way to buy shop items, as the `buy_item` effect does. */
class ShopBuyingService(
    private val items: ShopItemService,
    private val buying: BuyService
) : BuyingManager {
    override fun getBuyStatus(player: Player, item: ApiShopItem, amount: Int, type: BuyType): BuyStatus {
        val shopItem = items.find(item.id) ?: return BuyStatus.CANNOT_BUY
        return buying.status(shopItem, player, amount, type)
    }

    override fun buy(player: Player, item: ApiShopItem, amount: Int, type: BuyType): Boolean {
        val shopItem = items.find(item.id)?.takeIf { buying.status(it, player, amount, type) == BuyStatus.ALLOW }
            ?: return false
        buying.buy(player, BuyOrder(item = shopItem, type = type, amount = amount))
        return true
    }
}
