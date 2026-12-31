package wiki.ecohub.ecoshop.effectssystem

import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.ecoshop.effectssystem.effects.EffectBuyItem
import wiki.ecohub.ecoshop.effectssystem.effects.EffectOpenShop
import wiki.ecohub.ecoshop.effectssystem.effects.EffectSellContainer
import wiki.ecohub.ecoshop.effectssystem.filters.FilterShopItem
import wiki.ecohub.ecoshop.effectssystem.triggers.TriggerBuyItem
import wiki.ecohub.ecoshop.effectssystem.triggers.TriggerSellItem
import wiki.ecohub.ecoshop.effectssystem.triggers.TriggerUseSellWand
import wiki.ecohub.ecoshop.items.service.BuyService
import wiki.ecohub.ecoshop.items.service.ShopItemService
import wiki.ecohub.ecoshop.selling.integration.SellConfigParser
import wiki.ecohub.ecoshop.sellwands.service.SellWandService
import wiki.ecohub.ecoshop.shops.service.ShopService
import wiki.ecohub.rules.effect.Effects
import wiki.ecohub.rules.filter.Filters
import wiki.ecohub.rules.trigger.Triggers

/** Every effects system node EcoShop adds. */
class EffectsSystemRegistrations(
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
