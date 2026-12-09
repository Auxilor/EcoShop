package com.willfp.ecoshop

import com.willfp.ecoshop.api.EcoShopApi
import com.willfp.ecoshop.categories.integration.CategoryItemPlaceholders
import com.willfp.ecoshop.categories.integration.CategoryLoader
import com.willfp.ecoshop.categories.service.CategoryRotations
import com.willfp.ecoshop.categories.service.ShopCategory
import com.willfp.ecoshop.categories.ui.CategoryMenus
import com.willfp.ecoshop.commands.CommandServices
import com.willfp.ecoshop.commands.SellCommandServices
import com.willfp.ecoshop.commands.ecoShopCommand
import com.willfp.ecoshop.commands.sellCommand
import com.willfp.ecoshop.commands.shopCommand
import com.willfp.ecoshop.core.api.EcoShopServices
import com.willfp.ecoshop.core.error.LoadReport
import com.willfp.ecoshop.core.event.BukkitEventDispatcher
import com.willfp.ecoshop.core.lifecycle.LifecycleManager
import com.willfp.ecoshop.core.placeholders.PlaceholderRegistrar
import com.willfp.ecoshop.core.pricing.DynamicPricer
import com.willfp.ecoshop.core.registry.CategoryOptions
import com.willfp.ecoshop.core.registry.ConfigDrivenRegistry
import com.willfp.ecoshop.core.text.ShopText
import com.willfp.ecoshop.history.integration.ShopLogListener
import com.willfp.ecoshop.history.service.ShopLogger
import com.willfp.ecoshop.items.integration.EcoShopAdapter
import com.willfp.ecoshop.items.integration.PriceTypeFormats
import com.willfp.ecoshop.items.integration.ShopItemFactory
import com.willfp.ecoshop.items.integration.ShopItemSettings
import com.willfp.ecoshop.items.service.BuyService
import com.willfp.ecoshop.items.service.DynamicPricingDecay
import com.willfp.ecoshop.items.service.ItemSales
import com.willfp.ecoshop.items.service.SellingParts
import com.willfp.ecoshop.items.service.ShopBuyingService
import com.willfp.ecoshop.items.service.ShopItemCatalogueService
import com.willfp.ecoshop.items.service.ShopItemService
import com.willfp.ecoshop.items.service.ShopSellingService
import com.willfp.ecoshop.items.ui.ItemMenuContext
import com.willfp.ecoshop.items.ui.ShopItemMenus
import com.willfp.ecoshop.libreforge.LibreforgeRegistrations
import com.willfp.ecoshop.rotation.integration.RotationPlaceholders
import com.willfp.ecoshop.sellchests.integration.SellChestAccessListener
import com.willfp.ecoshop.sellchests.integration.SellChestListener
import com.willfp.ecoshop.sellchests.integration.SellChestPlaceholders
import com.willfp.ecoshop.sellchests.integration.SellChestTypeLoader
import com.willfp.ecoshop.sellchests.service.OfflineEarnings
import com.willfp.ecoshop.sellchests.service.SellChestCatalogueService
import com.willfp.ecoshop.sellchests.service.SellChestData
import com.willfp.ecoshop.sellchests.service.SellChestIndex
import com.willfp.ecoshop.sellchests.service.SellChestItem
import com.willfp.ecoshop.sellchests.service.SellChestLimits
import com.willfp.ecoshop.sellchests.service.SellChestService
import com.willfp.ecoshop.sellchests.service.SellChestTask
import com.willfp.ecoshop.sellchests.service.SellChestType
import com.willfp.ecoshop.sellchests.ui.SellChestHolograms
import com.willfp.ecoshop.selling.integration.SellConfigParser
import com.willfp.ecoshop.selling.service.SellEngine
import com.willfp.ecoshop.selling.service.SellQuoter
import com.willfp.ecoshop.selling.service.SellService
import com.willfp.ecoshop.selling.ui.SellGUI
import com.willfp.ecoshop.selling.ui.SellMessages
import com.willfp.ecoshop.selling.ui.SellValueFormat
import com.willfp.ecoshop.sellwands.integration.ContainerAccess
import com.willfp.ecoshop.sellwands.integration.SellWandListener
import com.willfp.ecoshop.sellwands.integration.SellWandLoader
import com.willfp.ecoshop.sellwands.integration.SellWandPlaceholders
import com.willfp.ecoshop.sellwands.service.ProfilePeriodStore
import com.willfp.ecoshop.sellwands.service.SellWand
import com.willfp.ecoshop.sellwands.service.SellWandCatalogueService
import com.willfp.ecoshop.sellwands.service.SellWandService
import com.willfp.ecoshop.sellwands.service.WandItem
import com.willfp.ecoshop.sellwands.service.WandLimiter
import com.willfp.ecoshop.sellwands.service.WandSeller
import com.willfp.ecoshop.sellwands.ui.WandInspector
import com.willfp.ecoshop.shops.integration.ShopFilterLookup
import com.willfp.ecoshop.shops.integration.ShopLoader
import com.willfp.ecoshop.shops.service.Shop
import com.willfp.ecoshop.shops.service.ShopCatalogueService
import com.willfp.ecoshop.shops.service.ShopService
import com.willfp.ecoshop.shops.ui.ShopMenus
import org.bukkit.event.Listener
import org.bukkit.plugin.ServicePriority
import wiki.ecohub.config.category.NativeConfigCategory
import wiki.ecohub.core.command.EcoCommand
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.block.guard.guardBlocks
import wiki.ecohub.math.NumberUtils
import wiki.ecohub.provider.ExternalProviderLoader
import wiki.ecohub.provider.economy.ExternalEconomyService
import wiki.ecohub.provider.metrics.EcoMetricsChart

/** Composition root: wiring only. */
class EcoShopPlugin : EcoPlugin() {
    private val report = LoadReport().apply { quiet = true }

    private val text = ShopText(this)
    private val settings = ShopItemSettings(this)
    private val pricer = DynamicPricer({ NumberUtils.evaluateExpression(it) }, { logger.warning(it) })
    private val items = ShopItemService()
    private val history = ShopLogger(this)

    private val valueFormat = SellValueFormat(text, PriceTypeFormats(items)::formatFor)
    private val messages = SellMessages(this, text)
    private val selling = SellService(
        SellQuoter(pricer, items::byStack) { settings.bulkChunkSize },
        SellEngine(
            callEvent = { BukkitEventDispatcher.dispatch(it) },
            payOffline = { player, value -> ExternalEconomyService.giveMoney(player, value.toBigDecimal()) },
            log = { if (settings.loggingEnabled) history.logSale(it) }
        )
    )
    private val sales = ItemSales(items, selling, messages)
    private val buying = BuyService(settings, BukkitEventDispatcher)
    private val itemMenus = ShopItemMenus(ItemMenuContext(this, buying, sales, messages, text))
    private val categoryMenus = CategoryMenus(this, items, itemMenus)

    private val categoryRegistry: ConfigDrivenRegistry<ShopCategory> = ConfigDrivenRegistry(
        id = "category",
        directory = "categories",
        displayName = "categories",
        loader = CategoryLoader(
            this,
            ShopItemFactory(settings, pricer, BukkitEventDispatcher),
            items,
            CategoryRotations(BukkitEventDispatcher, categoryMenus::onRotated)::onRotated
        ),
        report = report,
        options = CategoryOptions(onBeforeReload = ::beforeCategoriesReload)
    )

    private val shopRegistry: ConfigDrivenRegistry<Shop> = ConfigDrivenRegistry(
        id = "shop",
        directory = "shops",
        displayName = "shops",
        loader = ShopLoader(this),
        report = report,
        options = CategoryOptions(onBeforeReload = ::beforeShopsReload)
    )
    private val shopMenus = ShopMenus(categoryMenus, categoryRegistry::find)
    private val shops = ShopService(shopRegistry, categoryRegistry, shopMenus, categoryMenus)
    private val parser = SellConfigParser(ShopFilterLookup(shops, items))

    private val wandItem = WandItem(valueFormat, text)
    private val wandLoader = SellWandLoader(parser, wandItem)
    private val wandRegistry: ConfigDrivenRegistry<SellWand> = ConfigDrivenRegistry(
        id = "sellwand",
        directory = "sellwands",
        displayName = "sell wands",
        loader = wandLoader,
        report = report,
        options = CategoryOptions(onBeforeReload = wandLoader::unregisterAll)
    )
    private val access = ContainerAccess()
    private val wands = SellWandService(
        wandRegistry,
        wandItem,
        WandSeller(this, selling, wandItem, WandLimiter(ProfilePeriodStore()), messages, text),
        access
    )
    private val inspector = WandInspector(this, selling, access, valueFormat)

    private val chestItem = SellChestItem(valueFormat)
    private val chestLoader = SellChestTypeLoader(parser, chestItem)
    private val chestRegistry: ConfigDrivenRegistry<SellChestType> = ConfigDrivenRegistry(
        id = "sellchest",
        directory = "sellchests",
        displayName = "sell chest types",
        loader = chestLoader,
        report = report,
        options = CategoryOptions(onBeforeReload = chestLoader::unregisterAll)
    )
    private val holograms = SellChestHolograms(this, valueFormat)
    private val chests = SellChestService(
        chestRegistry,
        chestItem,
        SellChestIndex(this, holograms, chestRegistry::find),
        SellChestLimits(this, text),
        OfflineEarnings(this)
    )
    private val chestListener = SellChestListener(this, chests)

    private val sellGui = SellGUI(this, items, sales)
    private val lifecycle = LifecycleManager(
        this,
        listOf(DynamicPricingDecay(items), SellChestTask(this, chests, selling, holograms, messages))
    )
    private val placeholderRegistrar = PlaceholderRegistrar(this)
    private val adapter = EcoShopAdapter(items, sales, BukkitEventDispatcher)

    override fun loadConfigCategories(): List<NativeConfigCategory> =
        listOf(wandRegistry, chestRegistry, categoryRegistry, shopRegistry)

    override fun handleEnable() {
        guardBlocks(onExplosion = chestListener::explode) { SellChestData.read(it) != null }

        sellGui.update()

        LibreforgeRegistrations(this, items, buying, shops, wands, parser).register()

        val api = EcoShopServices(
            items = ShopItemCatalogueService(items),
            shops = ShopCatalogueService(shops),
            buying = ShopBuyingService(items, buying),
            selling = ShopSellingService(items, sales, SellingParts(selling, messages, sellGui::open)),
            wands = SellWandCatalogueService(wands),
            chests = SellChestCatalogueService(chests)
        )
        server.servicesManager.register(EcoShopApi::class.java, api, this, ServicePriority.Normal)
    }

    override fun handleReload() {
        wands.loadFilters(parser) { logger.warning(it) }
        chests.loadFilters(parser) { logger.warning(it) }
        inspector.clear()

        sellGui.update()

        shops.registerCommands { shopCommand(it, shops) }
        categoryRegistry.all().forEach { it.scheduler?.start() }

        placeholderRegistrar.registerAll(
            listOf(
                RotationPlaceholders { categoryRegistry.find(it)?.scheduler },
                SellWandPlaceholders(wands),
                SellChestPlaceholders(chests.limits, text),
                CategoryItemPlaceholders(categoryRegistry::all)
            )
        )

        chests.index.rescanLoaded()
        chests.index.markAllDirty()
        lifecycle.restart()

        if (!report.quiet) {
            logger.info(report.summary())
        }
        report.reset()
    }

    override fun handleAfterLoad() {
        report.quiet = false
    }

    override fun handleDisable() {
        lifecycle.stop()
        holograms.clear()
        inspector.clear()
        categoryRegistry.all().forEach { it.stopRotation() }
    }

    override fun getExternalProviderLoaders(): List<ExternalProviderLoader> =
        listOf(ExternalProviderLoader("EcoShop") { adapter })

    override fun loadListeners(): List<Listener> = listOf(
        ShopLogListener(history, settings),
        SellWandListener(this, wands, inspector),
        SellChestAccessListener(this, chests),
        chestListener
    )

    override fun loadPluginCommands(): List<EcoCommand> {
        val sell = SellCommandServices(sellGui, selling, sales, messages)
        return listOf(
            ecoShopCommand(CommandServices(items, shops, history, wands, chests, sell)),
            sellCommand(items, sell)
        )
    }

    override fun getCustomCharts() = listOf(
        EcoMetricsChart.SingleLine("total_shops") { shops.all().size },
        EcoMetricsChart.SingleLine("total_shop_categories") { categoryRegistry.all().size },
        EcoMetricsChart.SingleLine("total_shop_items") { items.all().size },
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

    private fun beforeCategoriesReload() {
        categoryRegistry.all().forEach { it.stopRotation() }
        items.clear()
        itemMenus.clear()
        categoryMenus.clear()
    }

    private fun beforeShopsReload() {
        shops.unregisterCommands()
        shopMenus.clear()
    }
}
