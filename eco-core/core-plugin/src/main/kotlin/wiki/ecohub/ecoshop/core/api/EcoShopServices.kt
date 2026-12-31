package wiki.ecohub.ecoshop.core.api

import wiki.ecohub.ecoshop.api.EcoShopApi
import wiki.ecohub.ecoshop.api.buy.BuyingManager
import wiki.ecohub.ecoshop.api.chest.SellChestsManager
import wiki.ecohub.ecoshop.api.item.ShopItemsManager
import wiki.ecohub.ecoshop.api.sell.SellingManager
import wiki.ecohub.ecoshop.api.shop.ShopsManager
import wiki.ecohub.ecoshop.api.wand.SellWandsManager

/** The API, as registered with the services manager. */
class EcoShopServices(
    override val items: ShopItemsManager,
    override val shops: ShopsManager,
    override val buying: BuyingManager,
    override val selling: SellingManager,
    override val wands: SellWandsManager,
    override val chests: SellChestsManager
) : EcoShopApi
