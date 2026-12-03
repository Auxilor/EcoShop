package com.willfp.ecoshop

import com.willfp.ecoshop.commands.ecoShopCommand
import com.willfp.ecoshop.commands.sellCommand
import com.willfp.ecoshop.integrations.EcoShopAdapter
import com.willfp.ecoshop.libreforge.EffectBuyItem
import com.willfp.ecoshop.libreforge.EffectOpenShop
import com.willfp.ecoshop.libreforge.EffectSellContainer
import com.willfp.ecoshop.libreforge.FilterShopItem
import com.willfp.ecoshop.libreforge.TriggerBuyItem
import com.willfp.ecoshop.libreforge.TriggerSellItem
import com.willfp.ecoshop.libreforge.TriggerUseSellWand
import com.willfp.ecoshop.logging.ShopLogListener
import com.willfp.ecoshop.sellchest.SellChestData
import com.willfp.ecoshop.sellchest.SellChestHolograms
import com.willfp.ecoshop.sellchest.SellChestIndex
import com.willfp.ecoshop.sellchest.SellChestListener
import com.willfp.ecoshop.sellchest.SellChestTask
import com.willfp.ecoshop.sellchest.SellChestTypes
import com.willfp.ecoshop.sellwand.SellWandListener
import com.willfp.ecoshop.sellwand.SellWands
import com.willfp.ecoshop.sellwand.WandInspector
import com.willfp.ecoshop.shop.DynamicPricingDecayTask
import com.willfp.ecoshop.shop.ShopCategories
import com.willfp.ecoshop.shop.ShopItems
import com.willfp.ecoshop.shop.Shops
import com.willfp.ecoshop.shop.gui.SellGUI
import org.bukkit.event.Listener
import wiki.ecohub.config.category.NativeConfigCategory
import wiki.ecohub.core.command.EcoCommand
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.scheduler.EcoTask
import wiki.ecohub.game.block.guard.guardBlocks
import wiki.ecohub.provider.ExternalProviderLoader
import wiki.ecohub.provider.metrics.EcoMetricsChart
import wiki.ecohub.rules.effect.Effects
import wiki.ecohub.rules.filter.Filters
import wiki.ecohub.rules.trigger.Triggers

internal lateinit var plugin: EcoShopPlugin
    private set

class EcoShopPlugin : EcoPlugin() {
    private var decayTask: EcoTask? = null

    init {
        plugin = this
    }

    override fun loadConfigCategories(): List<NativeConfigCategory> {
        return listOf(
            SellWands,
            SellChestTypes,
            ShopCategories,
            Shops
        )
    }

    override fun handleEnable() {
        guardBlocks(onExplosion = SellChestListener::explode) { SellChestData.read(it) != null }

        SellGUI.update()

        Filters.register(FilterShopItem)
        Triggers.register(TriggerBuyItem)
        Triggers.register(TriggerSellItem)
        Triggers.register(TriggerUseSellWand)
        Effects.register(EffectBuyItem)
        Effects.register(EffectOpenShop)
        Effects.register(EffectSellContainer)
    }

    override fun handleReload() {
        SellWands.values().forEach { it.loadFilter() }
        SellChestTypes.values().forEach { it.loadFilter() }
        WandInspector.clear()

        SellGUI.update()

        decayTask?.cancel()
        decayTask = scheduler.global().runTimer(DynamicPricingDecayTask(), 1200L, 1200L)

        registerPlaceholders(this)

        SellChestIndex.rescanLoaded()
        SellChestIndex.markAllDirty()
        SellChestTask.start()
    }

    override fun handleDisable() {
        SellChestTask.stop()
        SellChestHolograms.clear()
        WandInspector.clear()
        ShopCategories.values().forEach { it.stopRotation() }
    }

    override fun getExternalProviderLoaders(): List<ExternalProviderLoader> {
        return listOf(
            ExternalProviderLoader("EcoShop") { EcoShopAdapter }
        )
    }

    override fun loadListeners(): List<Listener> {
        return listOf(ShopLogListener, SellWandListener, SellChestListener)
    }

    override fun loadPluginCommands(): List<EcoCommand> {
        return listOf(
            ecoShopCommand(),
            sellCommand()
        )
    }

    override fun getCustomCharts() = listOf(
        EcoMetricsChart.SingleLine("total_shops") { Shops.values().size },
        EcoMetricsChart.SingleLine("total_shop_categories") { ShopCategories.values().size },
        EcoMetricsChart.SingleLine("total_shop_items") { ShopItems.values().size },
        EcoMetricsChart.SimplePie("use_local_storage") {
            if (configYml.getBool("use-local-storage")) "local" else "shared"
        },
        EcoMetricsChart.SimplePie("register_permissions") {
            if (configYml.getBool("shop-items.register-permissions")) "enabled" else "disabled"
        },
        EcoMetricsChart.SimplePie("sell_all_button") {
            if (configYml.getBool("sell-menu.sell-all-button.enabled")) "enabled" else "disabled"
        }
    )
}
