package com.willfp.ecoshop.api.event

import com.willfp.ecoshop.api.item.ShopItem

/** An event about one shop item being bought or sold. */
interface ShopEvent {
    /** The shop item being bought or sold. */
    val shopItem: ShopItem
}
