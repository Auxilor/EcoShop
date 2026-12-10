package com.willfp.ecoshop.core.api

import com.willfp.ecoshop.api.EcoShopApi
import com.willfp.ecoshop.api.buy.BuyingManager
import com.willfp.ecoshop.api.chest.SellChestsManager
import com.willfp.ecoshop.api.item.ShopItemsManager
import com.willfp.ecoshop.api.sell.SellingManager
import com.willfp.ecoshop.api.shop.ShopsManager
import com.willfp.ecoshop.api.wand.SellWandsManager

/** The API, as registered with the services manager. */
class EcoShopServices(
    override val items: ShopItemsManager,
    override val shops: ShopsManager,
    override val buying: BuyingManager,
    override val selling: SellingManager,
    override val wands: SellWandsManager,
    override val chests: SellChestsManager
) : EcoShopApi
