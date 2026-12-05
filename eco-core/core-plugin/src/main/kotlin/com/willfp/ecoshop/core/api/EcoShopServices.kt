package com.willfp.ecoshop.core.api

import com.willfp.ecoshop.api.EcoShopApi
import com.willfp.ecoshop.api.item.ShopItemsManager

/** The API, as registered with the services manager. */
class EcoShopServices(
    override val items: ShopItemsManager
) : EcoShopApi
