package wiki.ecohub.ecoshop.commands

import wiki.ecohub.ecoshop.items.service.ShopItem
import wiki.ecohub.ecoshop.items.service.ShopItemService
import org.bukkit.Bukkit
import wiki.ecohub.core.command.CommandContext

internal val giveAmountCompletions = listOf("1", "8", "16")

/**
 * The shop items named by argument [index]: one, or every item for `all`.
 */
internal fun CommandContext<*>.shopItems(items: ShopItemService, index: Int): List<ShopItem> {
    val id = argument(index, "must-specify-item")
    val matched = if (id.equals("all", true)) items.all().toList() else listOfNotNull(items.find(id))
    return matched.ifEmpty { fail("invalid-item") }
}

internal fun shopItemIdsAndAll(items: ShopItemService): List<String> = items.all().map { it.id } + "all"

internal fun playerNamesAndAll(): List<String> = Bukkit.getOnlinePlayers().map { it.name } + "all"

