package wiki.ecohub.ecoshop.api.buy

import wiki.ecohub.ecoshop.api.item.BuyStatus
import wiki.ecohub.ecoshop.api.item.BuyType
import wiki.ecohub.ecoshop.api.item.ShopItem
import org.bukkit.entity.Player

/** Buying shop items. [amount] counts items, not multiples of the item's `buyAmount`. */
interface BuyingManager {
    /** If [player] can buy [item] [amount] times with the [type] price, and why not when they cannot. */
    fun getBuyStatus(player: Player, item: ShopItem, amount: Int, type: BuyType): BuyStatus

    /**
     * [player] buys [item] [amount] times with the [type] price, as the `buy_item` effect does:
     * checks the status, fires `EcoShopBuyEvent`, charges the price, gives the item, runs the buy
     * effects and counts the purchase towards the limits.
     *
     * @return False, with nothing bought, when the status is not [BuyStatus.ALLOW] or the item is not loaded.
     */
    fun buy(player: Player, item: ShopItem, amount: Int, type: BuyType): Boolean

    /**
     * The [type] price of buying [item] [amount] times, as the buy menu shows it, with the
     * player's buy multipliers.
     *
     * @return The price, or empty when the item has no [type] price or is not loaded.
     */
    fun getPriceDisplay(player: Player, item: ShopItem, amount: Int, type: BuyType): String
}
