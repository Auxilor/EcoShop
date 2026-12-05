package com.willfp.ecoshop.api.item

/** An item in a category's `items` list. */
interface ShopItem {
    val id: String

    /** The `name`, or the display item's name, with colour codes. */
    val displayName: String
}
