package com.willfp.ecoshop.commands

import com.willfp.ecoshop.items.service.ItemCounter
import com.willfp.ecoshop.items.service.ShopItem

/**
 * What `resetbuys` and `resetsells` reset, and the lang keys they reply with.
 */
internal enum class ResetKind(
    val command: String,
    val key: String,
    val counter: (ShopItem) -> ItemCounter
) {
    BUYS(command = "resetbuys", key = "reset-buys", counter = { it.bought }),

    SELLS(command = "resetsells", key = "reset-sells", counter = { it.sold })
}
