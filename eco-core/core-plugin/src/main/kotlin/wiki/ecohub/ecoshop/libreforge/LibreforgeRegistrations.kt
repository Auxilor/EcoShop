package wiki.ecohub.ecoshop.libreforge

import wiki.ecohub.ecoshop.items.service.BuyService
import wiki.ecohub.ecoshop.items.service.ShopItemService
import wiki.ecohub.ecoshop.libreforge.effects.EffectBuyItem
import wiki.ecohub.ecoshop.libreforge.effects.EffectOpenShop
import wiki.ecohub.ecoshop.libreforge.effects.EffectSellContainer
import wiki.ecohub.ecoshop.libreforge.filters.FilterShopItem
import wiki.ecohub.ecoshop.libreforge.triggers.TriggerBuyItem
import wiki.ecohub.ecoshop.libreforge.triggers.TriggerSellItem
import wiki.ecohub.ecoshop.libreforge.triggers.TriggerUseSellWand
import wiki.ecohub.ecoshop.selling.integration.SellConfigParser
import wiki.ecohub.ecoshop.sellwands.service.SellWandService
import wiki.ecohub.ecoshop.shops.service.ShopService
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.rules.effect.Effects
import wiki.ecohub.rules.filter.Filters
import wiki.ecohub.rules.trigger.Triggers

/** Every libreforge node EcoShop adds. */
class LibreforgeRegistrations(
    private val plugin: EcoPlugin,
    private val items: ShopItemService,
    private val buying: BuyService,
    private val shops: ShopService,
    private val wands: SellWandService,
    private val parser: SellConfigParser
) {
    fun register() {
        Filters.register(FilterShopItem)
        Triggers.register(TriggerBuyItem)
        Triggers.register(TriggerSellItem)
        Triggers.register(TriggerUseSellWand)
        Effects.register(EffectBuyItem(items, shops, buying))
        Effects.register(EffectOpenShop(shops))
        Effects.register(EffectSellContainer(plugin, wands, parser))
    }
}
