package wiki.ecohub.ecoshop.items.service

import wiki.ecohub.ecoshop.api.event.EcoShopBuyEvent
import wiki.ecohub.ecoshop.api.event.EcoShopSellEvent
import wiki.ecohub.ecoshop.api.item.BuyType
import wiki.ecohub.ecoshop.api.sell.SellSource
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.price.Price

/** The buy event as fired, carrying the eco [price] a listener may replace. */
class ItemBuyEvent(
    player: Player,
    shopItem: ShopItem,
    buyType: BuyType,
    amount: Int,
    var price: Price,
    private val payAmountFor: (Price) -> Double
) : EcoShopBuyEvent(player, shopItem, buyType, amount) {
    override val value: Double
        get() = price.getValue(player)

    override val payAmount: Double
        get() = payAmountFor(price)
}

/** The sell event as fired, carrying the eco [price] a listener may replace. */
class ItemSellEvent(
    player: Player,
    shopItem: ShopItem,
    item: ItemStack,
    amount: Int,
    source: SellSource,
    var price: Price
) : EcoShopSellEvent(player, shopItem, item, amount, source) {
    override val value: Double
        get() = price.getValue(player)
}
