package com.willfp.ecoshop.libreforge

import com.willfp.ecoshop.items.service.BuyService
import com.willfp.ecoshop.items.service.ShopItemService
import com.willfp.ecoshop.libreforge.effects.EffectBuyItem
import com.willfp.ecoshop.libreforge.effects.EffectOpenShop
import com.willfp.ecoshop.libreforge.effects.EffectSellContainer
import com.willfp.ecoshop.libreforge.filters.FilterShopItem
import com.willfp.ecoshop.libreforge.triggers.TriggerBuyItem
import com.willfp.ecoshop.libreforge.triggers.TriggerSellItem
import com.willfp.ecoshop.libreforge.triggers.TriggerUseSellWand
import com.willfp.ecoshop.selling.integration.SellConfigParser
import com.willfp.ecoshop.sellwands.service.SellWandService
import com.willfp.ecoshop.shops.service.ShopService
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
