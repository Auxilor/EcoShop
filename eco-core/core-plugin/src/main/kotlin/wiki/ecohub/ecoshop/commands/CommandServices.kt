package wiki.ecohub.ecoshop.commands

import wiki.ecohub.ecoshop.history.service.ShopLogger
import wiki.ecohub.ecoshop.items.service.ItemSales
import wiki.ecohub.ecoshop.items.service.ShopItemService
import wiki.ecohub.ecoshop.sellchests.service.SellChestService
import wiki.ecohub.ecoshop.selling.service.SellService
import wiki.ecohub.ecoshop.selling.ui.SellGUI
import wiki.ecohub.ecoshop.selling.ui.SellMessages
import wiki.ecohub.ecoshop.sellwands.service.SellWandService
import wiki.ecohub.ecoshop.shops.service.ShopService

/** What `/sell` calls. */
class SellCommandServices(
    val gui: SellGUI,
    val selling: SellService,
    val sales: ItemSales,
    val messages: SellMessages
)

/** What the commands call. */
class CommandServices(
    val items: ShopItemService,
    val shops: ShopService,
    val history: ShopLogger,
    val wands: SellWandService,
    val chests: SellChestService,
    val sell: SellCommandServices
)
