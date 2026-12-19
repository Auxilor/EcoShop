package wiki.ecohub.ecoshop.items.service

import wiki.ecohub.ecoshop.api.item.BuyType
import wiki.ecohub.ecoshop.api.sell.SellSource
import wiki.ecohub.ecoshop.core.event.EventDispatcher
import wiki.ecohub.ecoshop.core.persistence.ItemKeys
import wiki.ecohub.ecoshop.core.pricing.DynamicPricer
import wiki.ecohub.ecoshop.core.pricing.DynamicPricingConfig
import wiki.ecohub.ecoshop.core.pricing.PriceDynamicConfig
import wiki.ecohub.ecoshop.items.integration.ShopItemSettings
import wiki.ecohub.ecoshop.selling.model.SellBypass
import wiki.ecohub.ecoshop.selling.service.SellCandidate
import org.bukkit.Material
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.core.price.ConfiguredPrice
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.item.builder.ItemStackBuilder
import wiki.ecohub.game.item.fast
import wiki.ecohub.math.NumberUtils
import wiki.ecohub.rules.condition.ConditionList
import wiki.ecohub.rules.condition.Conditions
import wiki.ecohub.rules.holder.EmptyProvidedHolder
import wiki.ecohub.ui.placeholder.PlaceholderContext
import wiki.ecohub.ui.text.StringUtils
import java.util.concurrent.ConcurrentHashMap

/** An item in a category's `items` list: its prices, limits, display and counters. */
class ShopItem(
    val config: Config,
    val dynamicPricing: DynamicPricingConfig?,
    private val settings: ShopItemSettings,
    private val pricer: DynamicPricer,
    private val events: EventDispatcher,
    context: ViolationContext
) : SellCandidate {
    override val id: String = config.getString("id")

    val item = if (config.has("item")) Items.lookup(config.getString("item")) else null

    private val effects = ItemEffects(config, context)

    override val buyAmount = config.getIntOrNull("buy.amount") ?: 1

    private val baseDisplayItem = ItemStackBuilder(
        if (config.has("gui.display.item")) {
            Items.lookup(config.getString("gui.display.item")).getItem()
        } else {
            item?.run { getItem().clone() } ?: ItemStack(Material.AIR)
        }
    )
        .setAmount(buyAmount)
        .addLoreLines(config.getStrings("gui.display.lore"))
        .apply { config.getStringOrNull("gui.display.name")?.let { setDisplayName(it) } }
        .build()

    val displayItem: ItemStack
        get() = baseDisplayItem.clone()

    private val soldOutDisplayItem = (config.getStringOrNull("gui.display.sold-out-item") ?: settings.soldOutItem)
        ?.takeIf { it.isNotBlank() }
        ?.let { lookup ->
            ItemStackBuilder(Items.lookup(lookup).getItem())
                .setAmount(buyAmount)
                .addLoreLines(config.getStrings("gui.display.lore"))
                .build()
        }

    /** The lore lines added under the price lines, formatted when rendered so placeholders work. */
    val bottomLore: List<String> = config.getStrings("gui.display.bottom-lore")

    private val configuredName = config.getFormattedStringOrNull("name")

    override val displayName: String
        get() = configuredName ?: displayItem.fast().getDisplayName()

    val row = config.getInt("gui.row")

    val column = config.getInt("gui.column")

    val page = config.getInt("gui.page")

    val hasFixedPosition: Boolean = config.has("gui.row")

    val rotationEnabled: Boolean = config.getBoolOrNull("rotation.enabled") == true

    val rotationWeight: Int = config.getIntOrNull("rotation.weight") ?: 1

    val alwaysShow: Boolean = config.getBoolOrNull("rotation.always-show") == true

    override val isBuyable = config.has("buy")

    override val isSellable = config.has("sell")

    val hasAltBuy = config.has("alt-buy")

    val buyPrice = ConfiguredPrice.create(config.getSubsection("buy"))

    val altBuyPrice = ConfiguredPrice.create(config.getSubsection("alt-buy"))

    override val sellPrice = ConfiguredPrice.create(config.getSubsection("sell"))

    private val buyConditions = Conditions.compile(
        config.getSubsections("buy.conditions"),
        context.with("buy conditions")
    )

    private val altBuyConditions = Conditions.compile(
        config.getSubsections("alt-buy.conditions"),
        context.with("alt buy conditions")
    )

    private val sellConditions = Conditions.compile(
        config.getSubsections("sell.conditions"),
        context.with("sell conditions")
    )

    val isShowingQuickBuySell = config.getBoolOrNull("gui.show-quick-buy-sell") != false

    override val buyLimit = config.getIntOrNull("buy.limit") ?: Int.MAX_VALUE

    override val globalBuyLimit = config.getIntOrNull("buy.global-limit") ?: Int.MAX_VALUE

    override val sellLimit = config.getIntOrNull("sell.limit") ?: Int.MAX_VALUE

    override val globalSellLimit = config.getIntOrNull("sell.global-limit") ?: Int.MAX_VALUE

    val maxAtOnce = config.getIntOrNull("buy.max-at-once") ?: Int.MAX_VALUE

    override val rawSellValueExpression: String? =
        config.getStringOrNull("sell.value", false, StringUtils.FormatOption.WITHOUT_PLACEHOLDERS)

    override val hasSellConditions: Boolean = config.getSubsections("sell.conditions").isNotEmpty()

    override val sellDynamicConfig: PriceDynamicConfig?
        get() = dynamicPricing?.sell

    private val categories: MutableSet<String> = ConcurrentHashMap.newKeySet()

    override val categoryIds: Set<String>
        get() = categories

    private val counterLock = Any()

    /** The server-wide counters dynamic pricing reads. */
    val dynamicState = DynamicPricingState(id)

    /** How many times each player, and the server, has bought this item. */
    val bought = ItemCounter(key = ItemKeys.timesBought(id), lock = counterLock)

    /** How many times each player, and the server, has sold this item. */
    val sold = ItemCounter(key = ItemKeys.timesSold(id), lock = counterLock)

    fun addCategory(categoryId: String) {
        categories += categoryId
    }

    /** The icon to show [player], swapped for the sold out icon once the item is out of stock. */
    fun getDisplayItem(player: Player): ItemStack =
        soldOutDisplayItem?.takeIf { isSoldOut(player) }?.clone() ?: displayItem

    fun getBuyPrice(buyType: BuyType): ConfiguredPrice? = when (buyType) {
        BuyType.ALT -> altBuyPrice
        BuyType.NORMAL -> buyPrice
    }

    fun buyConditions(buyType: BuyType): ConditionList =
        if (buyType == BuyType.ALT) altBuyConditions else buyConditions

    /** Dynamic pricing's factor on the [buyType] price for [player]. */
    fun buyMultiplier(buyType: BuyType, player: Player): Double {
        val baseValue = getBuyPrice(buyType)?.getValue(player) ?: return 1.0
        val config = if (buyType == BuyType.ALT) dynamicPricing?.altBuy else dynamicPricing?.buy
        return dynamicFactor(config, baseValue)
    }

    /** Dynamic pricing's factor on the sell price for [player]. */
    fun sellMultiplier(player: Player): Double {
        val baseValue = sellPrice?.getValue(player) ?: return 1.0
        return dynamicFactor(dynamicPricing?.sell, baseValue)
    }

    private fun dynamicFactor(config: PriceDynamicConfig?, baseValue: Double): Double = pricer.factor(
        config = config,
        baseValue = baseValue,
        buys = dynamicState.globalBuys(),
        sells = dynamicState.globalSells(),
        warnKey = id
    )

    /** The most times [player] can buy this item at once. */
    fun getMaxBuysAtOnce(player: Player): Int = maxAtOnce.coerceAtMost(getBuysLeft(player))

    /** Whether this item is out of stock for [player], from their own buy limit or the global one. */
    fun isSoldOut(player: OfflinePlayer): Boolean =
        isBuyable && (getBuysLeft(player) <= 0 || bought.global() >= globalBuyLimit)

    fun getBuysLeft(player: OfflinePlayer): Int = buyLimit - bought.total(player)

    fun getSellsLeft(player: OfflinePlayer): Int = sellLimit - sold.total(player)

    /** Adds [amount] to the player, global and dynamic buy counters together. */
    fun recordBuy(player: OfflinePlayer, amount: Int) {
        synchronized(counterLock) {
            bought.addPlayer(player, amount)
            bought.addGlobal(amount)
            dynamicState.addBuys(amount)
        }
    }

    override fun recordSell(player: OfflinePlayer, amount: Int, bypass: SellBypass) {
        if (amount <= 0) {
            return
        }

        synchronized(counterLock) {
            if (!bypass.playerLimits) {
                sold.addPlayer(player, amount)
            }
            if (!bypass.globalLimits) {
                sold.addGlobal(amount)
            }
            if (!bypass.dynamicPricing) {
                dynamicState.addSells(amount)
            }
        }
    }

    override fun matchesForSale(itemStack: ItemStack): Boolean {
        val shopItem = item ?: return false
        return if (settings.strictMatch) itemStack.isSimilar(shopItem.getItem()) else shopItem.matches(itemStack)
    }

    override fun totalSells(player: OfflinePlayer): Int = sold.total(player)

    override fun totalGlobalSells(): Int = sold.global()

    override fun dynamicGlobalBuys(): Int = dynamicState.globalBuys()

    override fun dynamicGlobalSells(): Int = dynamicState.globalSells()

    override fun hasSellPermission(player: Player): Boolean = player.hasPermission("ecoshop.sell.$id")

    override fun sellConditionsMet(player: Player): Boolean =
        sellConditions.areMet(player.toDispatcher(), EmptyProvidedHolder)

    override fun baseSellValue(player: Player?): Double = if (player != null) {
        sellPrice?.getValue(player) ?: 0.0
    } else {
        rawSellValueExpression?.let { NumberUtils.evaluateExpression(it, PlaceholderContext.EMPTY) } ?: 0.0
    }

    override fun isEconomyPrice(): Boolean = sellPrice?.getIdentifier() == "eco:economy"

    override fun fireSellEvent(player: Player, stack: ItemStack, units: Int, source: SellSource): Double {
        val event = ItemSellEvent(
            player,
            this,
            stack,
            units,
            source,
            checkNotNull(sellPrice) { "$id has no sell price" }.price
        )
        events.dispatch(event)
        return event.multiplier
    }

    override fun triggerSellEffects(player: Player, units: Int) {
        effects.triggerSell(player, units, (sellPrice?.getValue(player) ?: 0.0) * units)
    }

    /** Runs the buy effects for [player] buying [units] at [altValue] in total. */
    fun triggerBuyEffects(player: Player, units: Int, altValue: Double) {
        effects.triggerBuy(player, units, altValue)
    }

    override fun giveSellPayout(player: Player, multiplier: Double) {
        sellPrice?.giveTo(player, multiplier)
    }
}
