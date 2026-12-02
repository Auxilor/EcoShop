package com.willfp.ecoshop.commands

import com.willfp.ecoshop.shop.ShopItem
import com.willfp.ecoshop.shop.ShopItems
import org.bukkit.Bukkit
import wiki.ecohub.core.command.CommandContext

internal val giveAmountCompletions = listOf("1", "8", "16")

/**
 * The shop items named by argument [index]: one, or every item for `all`.
 */
internal fun CommandContext<*>.shopItems(index: Int): List<ShopItem> {
    val id = argument(index, "must-specify-item")
    val items = if (id.equals("all", true)) ShopItems.values().toList() else listOfNotNull(ShopItems[id])
    return items.ifEmpty { fail("invalid-item") }
}

internal fun shopItemIdsAndAll(): List<String> = ShopItems.values().map { it.id } + "all"

internal fun playerNamesAndAll(): List<String> = Bukkit.getOnlinePlayers().map { it.name } + "all"

