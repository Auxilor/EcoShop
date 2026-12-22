package wiki.ecohub.ecoshop.commands

import wiki.ecohub.core.command.command
import wiki.ecohub.core.command.reloadSubcommand
import wiki.ecohub.core.plugin.EcoPlugin

internal fun EcoPlugin.ecoShopCommand(services: CommandServices) =
    command(name = "ecoshop", permission = "ecoshop.command.ecoshop") {
        reloadSubcommand(
            "ecoshop.command.reload",
            "shops" to { services.shops.all().size },
            "categories" to { services.shops.categories.all().size }
        )
        resetCountsCommand(ResetKind.BUYS, services.items)
        resetCountsCommand(ResetKind.SELLS, services.items)
        resetDynamicPricingCommand(services.items)
        rotateCommand(services.shops)
        historyCommand(services.history)
        giveWandCommand(services.wands)
        giveSellChestCommand(services.chests)
        sellChestCountCommand(services.chests)
    }
