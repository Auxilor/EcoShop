package com.willfp.ecoshop.commands

import com.willfp.ecoshop.EcoShopPlugin
import com.willfp.ecoshop.shop.ShopCategories
import com.willfp.ecoshop.shop.Shops
import wiki.ecohub.core.command.command
import wiki.ecohub.core.command.reloadSubcommand

internal fun EcoShopPlugin.ecoShopCommand() = command(name = "ecoshop", permission = "ecoshop.command.ecoshop") {
    reloadSubcommand(
        "ecoshop.command.reload",
        "shops" to { Shops.values().size },
        "categories" to { ShopCategories.values().size }
    )
    resetCountsCommand(ResetKind.BUYS)
    resetCountsCommand(ResetKind.SELLS)
    resetDynamicPricingCommand()
    rotateCommand()
    historyCommand()
    giveWandCommand()
    giveSellChestCommand()
    sellChestCountCommand()
}
