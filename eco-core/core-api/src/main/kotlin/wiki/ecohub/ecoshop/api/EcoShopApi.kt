package wiki.ecohub.ecoshop.api

import wiki.ecohub.ecoshop.api.buy.BuyingManager
import wiki.ecohub.ecoshop.api.chest.SellChestsManager
import wiki.ecohub.ecoshop.api.item.ShopItemsManager
import wiki.ecohub.ecoshop.api.sell.SellingManager
import wiki.ecohub.ecoshop.api.shop.ShopsManager
import wiki.ecohub.ecoshop.api.wand.SellWandsManager
import org.bukkit.Bukkit

/** EcoShop's public API, registered with Bukkit's services manager while EcoShop is enabled. */
interface EcoShopApi {
    /** Every loaded shop item, and how many times players and the server have bought and sold each. */
    val items: ShopItemsManager

    /** Every loaded shop and category, and opening them: the shop commands and the `open_shop` effect. */
    val shops: ShopsManager

    /** Buying shop items: the buy menus and the `buy_item` effect. */
    val buying: BuyingManager

    /** Selling to the shop: the sell menus, `/sell` and the sell GUI. */
    val selling: SellingManager

    /** Sell wand types and wand items: `/ecoshop givewand`. */
    val wands: SellWandsManager

    /** Sell chest types, chest items and players' placed chests: `/ecoshop givesellchest`. */
    val chests: SellChestsManager

    /** Looks up the registered API. */
    companion object {
        /**
         * Gets the API from Bukkit's services manager.
         *
         * @return The API.
         * @throws IllegalStateException When EcoShop is not enabled.
         */
        @JvmStatic
        fun get(): EcoShopApi =
            Bukkit.getServicesManager().load(EcoShopApi::class.java) ?: error("EcoShop is not enabled")
    }
}
