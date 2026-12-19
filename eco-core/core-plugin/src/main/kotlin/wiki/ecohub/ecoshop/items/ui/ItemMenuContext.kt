package wiki.ecohub.ecoshop.items.ui

import wiki.ecohub.ecoshop.core.text.ShopText
import wiki.ecohub.ecoshop.items.service.BuyService
import wiki.ecohub.ecoshop.items.service.ItemSales
import wiki.ecohub.ecoshop.selling.ui.SellMessages
import wiki.ecohub.core.plugin.EcoPlugin

/** What every shop item menu shares. */
class ItemMenuContext(
    val plugin: EcoPlugin,
    val buying: BuyService,
    val sales: ItemSales,
    val messages: SellMessages,
    val text: ShopText
)
