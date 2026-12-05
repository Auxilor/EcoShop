package com.willfp.ecoshop.api.sell

import com.willfp.ecoshop.api.item.ShopItem

/** One shop item's part of a container sale: [units] sold for [value] before the event multiplier. */
data class ContainerSaleLine(
    val shopItem: ShopItem,
    val units: Int,
    val value: Double
)
