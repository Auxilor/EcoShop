package com.willfp.ecoshop.api

import com.willfp.ecoshop.api.item.ShopItemsManager
import org.bukkit.Bukkit

/** EcoShop's public API, registered with Bukkit's services manager while EcoShop is enabled. */
interface EcoShopApi {
    /** Every loaded shop item. */
    val items: ShopItemsManager

    companion object {
        @JvmStatic
        fun get(): EcoShopApi =
            Bukkit.getServicesManager().load(EcoShopApi::class.java) ?: error("EcoShop is not enabled")
    }
}
