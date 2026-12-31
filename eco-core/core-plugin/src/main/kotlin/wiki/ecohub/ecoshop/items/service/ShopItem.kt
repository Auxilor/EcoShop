package wiki.ecohub.ecoshop.items.service

import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.core.price.ConfiguredPrice
import wiki.ecohub.ecoshop.api.item.BuyType
import wiki.ecohub.ecoshop.api.sell.SellSource
import wiki.ecohub.ecoshop.core.event.EventDispatcher
import wiki.ecohub.ecoshop.core.pricing.DynamicPricingConfig
import wiki.ecohub.ecoshop.core.pricing.PriceDynamicConfig
import wiki.ecohub.ecoshop.items.integration.ShopItemSettings
import wiki.ecohub.ecoshop.selling.service.SellCandidate
import wiki.ecohub.ecoshop.selling.service.SellCounters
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
    val pricing: ItemPricing,
    private val settings: ShopItemSettings,
    val counters: ItemCounters,
    private val events: EventDispatcher,
    context: ViolationContext
) : SellCandidate, SellCounters by counters {
    override val id: String = config.getString("id")

    val dynamicPricing: DynamicPricingConfig?
        get() = pricing.config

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

    override val isEconomyPrice: Boolean
        get() = sellPrice?.getIdentifier() == "eco:economy"

    private val categories: MutableSet<String> = ConcurrentHashMap.newKeySet()

    override val categoryIds: Set<String>
        get() = categories

    /** The server-wide counters dynamic pricing reads. */
    val dynamicState: DynamicPricingState
        get() = counters.dynamicState

    /** How many times each player, and the server, has bought this item. */
    val bought: ItemCounter
        get() = counters.bought

    /** How many times each player, and the server, has sold this item. */
    val sold: ItemCounter
        get() = counters.sold

    fun addCategory(categoryId: String) {
        categories += categoryId
    }

    /** The icon to show [player], swapped for the sold out icon once the item is out of stock. */
    fun getDisplayItem(player: Player): ItemStack =
        soldOutDisplayItem?.takeIf { isSoldOut(player) }?.clone() ?: displayItem

    fun buyConditions(buyType: BuyType): ConditionList =
        if (buyType == BuyType.ALT) altBuyConditions else buyConditions

    override fun matchesForSale(itemStack: ItemStack): Boolean {
        val shopItem = item ?: return false
        return if (settings.strictMatch) itemStack.isSimilar(shopItem.getItem()) else shopItem.matches(itemStack)
    }

    override fun hasSellPermission(player: Player): Boolean = player.hasPermission("ecoshop.sell.$id")

    override fun sellConditionsMet(player: Player): Boolean =
        sellConditions.areMet(player.toDispatcher(), EmptyProvidedHolder)

    override fun baseSellValue(player: Player?): Double = if (player != null) {
        sellPrice?.getValue(player) ?: 0.0
    } else {
        rawSellValueExpression?.let { NumberUtils.evaluateExpression(it, PlaceholderContext.EMPTY) } ?: 0.0
    }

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
