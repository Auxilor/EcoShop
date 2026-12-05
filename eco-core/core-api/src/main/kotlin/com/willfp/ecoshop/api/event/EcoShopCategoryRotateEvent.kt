package com.willfp.ecoshop.api.event

import com.willfp.ecoshop.api.shop.ShopCategory
import org.bukkit.event.Event
import org.bukkit.event.HandlerList

/** Fired after [category] rotates; its `activeRotatingItems` are the newly shown items. */
class EcoShopCategoryRotateEvent(
    val category: ShopCategory
) : Event() {
    override fun getHandlers(): HandlerList = handlerList

    companion object {
        @JvmStatic
        val handlerList = HandlerList()
    }
}
