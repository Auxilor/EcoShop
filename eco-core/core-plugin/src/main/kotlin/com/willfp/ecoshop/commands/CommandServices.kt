package com.willfp.ecoshop.commands

import com.willfp.ecoshop.history.service.ShopLogger
import com.willfp.ecoshop.items.service.ItemSales
import com.willfp.ecoshop.items.service.ShopItemService
import com.willfp.ecoshop.sellchests.service.SellChestService
import com.willfp.ecoshop.selling.service.SellService
import com.willfp.ecoshop.selling.ui.SellGUI
import com.willfp.ecoshop.selling.ui.SellMessages
import com.willfp.ecoshop.sellwands.service.SellWandService
import com.willfp.ecoshop.shops.service.ShopService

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
