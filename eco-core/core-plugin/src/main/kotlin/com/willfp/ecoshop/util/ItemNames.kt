package com.willfp.ecoshop.util

import org.bukkit.inventory.ItemStack

/**
 * This item named [name], unless it already has a name (an inline `name:"..."` in its lookup
 * string, or a custom item's own name), which is kept.
 *
 * @param name The formatted name, or null to keep the item as it is.
 * @return The item.
 */
fun ItemStack.withDefaultName(name: String?): ItemStack {
    val meta = itemMeta

    if (name != null && meta != null && !meta.hasDisplayName()) {
        @Suppress("DEPRECATION")
        meta.setDisplayName(name)
        itemMeta = meta
    }

    return this
}
