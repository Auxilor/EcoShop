package wiki.ecohub.ecoshop.commands

import wiki.ecohub.ecoshop.api.sell.SellSource
import wiki.ecohub.ecoshop.items.service.ShopItem
import wiki.ecohub.ecoshop.items.service.ShopItemService
import wiki.ecohub.ecoshop.selling.service.SellRequest
import wiki.ecohub.ecoshop.selling.service.Seller
import wiki.ecohub.ecoshop.selling.service.playerStorageTarget
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.command.CommandContext
import wiki.ecohub.core.command.playerCommand
import wiki.ecohub.core.plugin.EcoPlugin

/**
 * `/sell` opens the sell GUI; `hand`, `handall` and `all` sell from the inventory.
 */
internal fun EcoPlugin.sellCommand(items: ShopItemService, services: SellCommandServices) =
    playerCommand(name = "sell", permission = "ecoshop.command.sell") {
        subcommand(name = "hand", permission = "ecoshop.command.sell.hand") {
            executes {
                val itemStack = sender.inventory.itemInMainHand
                val shopItem = heldShopItem(items, itemStack)?.takeIf { it.matchesForSale(itemStack) && it.isSellable }

                if (shopItem == null || !services.sales.sellStack(itemStack, sender)) {
                    fail("not-sellable")
                }
            }
        }

        subcommand(name = "handall", permission = "ecoshop.command.sell.handall") {
            executes {
                val shopItem = heldShopItem(items, sender.inventory.itemInMainHand) ?: fail("not-sellable")
                sellMatching(services, "not-sellable") { stack -> shopItem.takeIf { it.matchesForSale(stack) } }
            }
        }

        subcommand(name = "all", permission = "ecoshop.command.sell.all") {
            executes {
                sellMatching(services, "no-sellable", null)
            }
        }

        executes {
            if (args.isEmpty()) {
                services.gui.open(sender)
            } else {
                fail("invalid-sell-type")
            }
        }
    }

private fun heldShopItem(items: ShopItemService, itemStack: ItemStack): ShopItem? =
    itemStack.takeUnless { it.type.isAir || it.amount == 0 }?.let { items.byStack(it) }

private fun CommandContext<Player>.sellMatching(
    services: SellCommandServices,
    emptyKey: String,
    resolveWith: ((ItemStack) -> ShopItem?)?
) {
    val request = SellRequest(Seller.Online(sender), SellSource.COMMAND, playerStorageTarget(sender))
    val result = services.selling.sell(request, resolveWith = resolveWith)

    if (result.soldUnits == 0) {
        fail(emptyKey)
    }

    services.messages.soldMultiple(sender, result)
}
