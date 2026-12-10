package com.willfp.ecoshop.items.ui

import com.willfp.ecoshop.core.text.ShopText
import com.willfp.ecoshop.items.service.BuyService
import com.willfp.ecoshop.items.service.ItemSales
import com.willfp.ecoshop.selling.ui.SellMessages
import wiki.ecohub.core.plugin.EcoPlugin

/** What every shop item menu shares. */
class ItemMenuContext(
    val plugin: EcoPlugin,
    val buying: BuyService,
    val sales: ItemSales,
    val messages: SellMessages,
    val text: ShopText
)
