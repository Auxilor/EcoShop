package wiki.ecohub.ecoshop

import org.bukkit.event.Listener
import org.bukkit.plugin.ServicePriority
import wiki.ecohub.config.category.NativeConfigCategory
import wiki.ecohub.core.command.EcoCommand
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.ecoshop.api.EcoShopApi
import wiki.ecohub.ecoshop.categories.integration.CategoryItemPlaceholders
import wiki.ecohub.ecoshop.categories.integration.CategoryLoader
import wiki.ecohub.ecoshop.categories.service.CategoryRotations
import wiki.ecohub.ecoshop.categories.service.ShopCategory
import wiki.ecohub.ecoshop.categories.ui.CategoryMenus
import wiki.ecohub.ecoshop.commands.CommandServices
import wiki.ecohub.ecoshop.commands.SellCommandServices
import wiki.ecohub.ecoshop.commands.ecoShopCommand
import wiki.ecohub.ecoshop.commands.sellCommand
import wiki.ecohub.ecoshop.commands.shopCommand
import wiki.ecohub.ecoshop.core.api.EcoShopServices
import wiki.ecohub.ecoshop.core.error.LoadReport
import wiki.ecohub.ecoshop.core.event.BukkitEventDispatcher
import wiki.ecohub.ecoshop.core.lifecycle.LifecycleManager
import wiki.ecohub.ecoshop.core.placeholders.PlaceholderRegistrar
import wiki.ecohub.ecoshop.core.pricing.DynamicPricer
import wiki.ecohub.ecoshop.core.registry.CategoryOptions
import wiki.ecohub.ecoshop.core.registry.ConfigDrivenRegistry
import wiki.ecohub.ecoshop.core.text.ShopText
import wiki.ecohub.ecoshop.effectssystem.EffectsSystemRegistrations
import wiki.ecohub.ecoshop.history.integration.ShopLogListener
import wiki.ecohub.ecoshop.history.service.ShopLogger
import wiki.ecohub.ecoshop.items.integration.EcoShopAdapter
import wiki.ecohub.ecoshop.items.integration.PriceTypeFormats
import wiki.ecohub.ecoshop.items.integration.ShopItemFactory
import wiki.ecohub.ecoshop.items.integration.ShopItemPermissions
import wiki.ecohub.ecoshop.items.integration.ShopItemSettings
import wiki.ecohub.ecoshop.items.service.BuyService
import wiki.ecohub.ecoshop.items.service.DynamicPricingDecay
import wiki.ecohub.ecoshop.items.service.ItemSales
import wiki.ecohub.ecoshop.items.service.SellingParts
import wiki.ecohub.ecoshop.items.service.ShopBuyingService
import wiki.ecohub.ecoshop.items.service.ShopItemCatalogueService
import wiki.ecohub.ecoshop.items.service.ShopItemService
import wiki.ecohub.ecoshop.items.service.ShopSellingService
import wiki.ecohub.ecoshop.items.ui.ItemMenuContext
import wiki.ecohub.ecoshop.items.ui.ShopItemMenus
import wiki.ecohub.ecoshop.rotation.integration.RotationPlaceholders
import wiki.ecohub.ecoshop.sellchests.integration.SellChestAccessListener
import wiki.ecohub.ecoshop.sellchests.integration.SellChestListener
import wiki.ecohub.ecoshop.sellchests.integration.SellChestPlaceholders
import wiki.ecohub.ecoshop.sellchests.integration.SellChestTypeLoader
import wiki.ecohub.ecoshop.sellchests.service.OfflineEarnings
import wiki.ecohub.ecoshop.sellchests.service.SellChestCatalogueService
import wiki.ecohub.ecoshop.sellchests.service.SellChestData
import wiki.ecohub.ecoshop.sellchests.service.SellChestIndex
import wiki.ecohub.ecoshop.sellchests.service.SellChestItem
import wiki.ecohub.ecoshop.sellchests.service.SellChestLimits
import wiki.ecohub.ecoshop.sellchests.service.SellChestService
import wiki.ecohub.ecoshop.sellchests.service.SellChestTask
import wiki.ecohub.ecoshop.sellchests.service.SellChestType
import wiki.ecohub.ecoshop.sellchests.ui.SellChestHolograms
import wiki.ecohub.ecoshop.selling.integration.SellConfigParser
import wiki.ecohub.ecoshop.selling.service.SellEngine
import wiki.ecohub.ecoshop.selling.service.SellQuoter
import wiki.ecohub.ecoshop.selling.service.SellService
import wiki.ecohub.ecoshop.selling.ui.SellGUI
import wiki.ecohub.ecoshop.selling.ui.SellMessages
import wiki.ecohub.ecoshop.selling.ui.SellValueFormat
import wiki.ecohub.ecoshop.sellwands.integration.ContainerAccess
import wiki.ecohub.ecoshop.sellwands.integration.SellWandListener
import wiki.ecohub.ecoshop.sellwands.integration.SellWandLoader
import wiki.ecohub.ecoshop.sellwands.integration.SellWandPlaceholders
import wiki.ecohub.ecoshop.sellwands.service.ProfilePeriodStore
import wiki.ecohub.ecoshop.sellwands.service.SellWand
import wiki.ecohub.ecoshop.sellwands.service.SellWandCatalogueService
import wiki.ecohub.ecoshop.sellwands.service.SellWandService
import wiki.ecohub.ecoshop.sellwands.service.WandItem
import wiki.ecohub.ecoshop.sellwands.service.WandLimiter
import wiki.ecohub.ecoshop.sellwands.service.WandSeller
import wiki.ecohub.ecoshop.sellwands.ui.WandInspector
import wiki.ecohub.ecoshop.shops.integration.ShopFilterLookup
import wiki.ecohub.ecoshop.shops.integration.ShopLoader
import wiki.ecohub.ecoshop.shops.service.Shop
import wiki.ecohub.ecoshop.shops.service.ShopCatalogueService
import wiki.ecohub.ecoshop.shops.service.ShopService
import wiki.ecohub.ecoshop.shops.ui.ShopMenus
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

    private val priceTypes = PriceTypeFormats(items)
    private val valueFormat = SellValueFormat(
        text = text,
        formatFor = priceTypes::formatFor,
        currentType = priceTypes::currentType
    )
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

        EffectsSystemRegistrations(this, items, buying, shops, wands, parser).register()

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

        if (settings.registerPermissions) {
            ShopItemPermissions.register(items.all().map { it.id })
        }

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
