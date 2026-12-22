package wiki.ecohub.ecoshop.commands

import wiki.ecohub.ecoshop.items.service.ShopItemService
import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder

internal fun CommandBuilder<CommandSender>.resetDynamicPricingCommand(shopItems: ShopItemService) = subcommand(
    name = "resetdynamicpricing",
    permission = "ecoshop.command.resetdynamicpricing"
) {
    executes {
        val items = shopItems(shopItems, 0)

        for (item in items) {
            item.dynamicState.reset()
        }

        if (items.size == 1) {
            reply("reset-dynamic-pricing", "item" to items.first().displayName)
        } else {
            reply("reset-dynamic-pricing-batch", "items" to items.size)
        }
    }

    completes {
        if (args.size == 1) shopItemIdsAndAll(shopItems) else emptyList()
    }
}
