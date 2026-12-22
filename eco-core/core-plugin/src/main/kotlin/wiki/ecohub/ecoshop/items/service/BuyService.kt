package wiki.ecohub.ecoshop.items.service

import wiki.ecohub.ecoshop.api.item.BuyStatus
import wiki.ecohub.ecoshop.api.item.BuyType
import wiki.ecohub.ecoshop.core.event.EventDispatcher
import wiki.ecohub.ecoshop.core.menu.ShopVenue
import wiki.ecohub.ecoshop.items.integration.ShopItemSettings
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.price.ConfiguredPrice
import wiki.ecohub.game.drop.DropQueue
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.holder.EmptyProvidedHolder
import wiki.ecohub.rules.trigger.TriggerData

/** One purchase: [amount] buys of [item] with its [type] price. */
data class BuyOrder(
    val item: ShopItem,
    val type: BuyType,
    val amount: Int,
    val venue: ShopVenue? = null,
    val bypassLimits: Boolean = false,
    val priceOverride: Double? = null
)

/** Checks and makes purchases from shop items. */
class BuyService(
    private val settings: ShopItemSettings,
    private val events: EventDispatcher
) {
    /** Whether [player] may buy [amount] of [item] with its [buyType] price. */
    fun status(item: ShopItem, player: Player, amount: Int, buyType: BuyType): BuyStatus {
        val price = item.getBuyPrice(buyType) ?: return BuyStatus.CANNOT_BUY

        return limitStatus(item, player, amount) ?: if (player.hasPermission("ecoshop.buy.${item.id}")) {
            paymentStatus(item, player, amount, buyType, price)
        } else {
            BuyStatus.NO_PERMISSION
        }
    }

    private fun paymentStatus(
        item: ShopItem,
        player: Player,
        amount: Int,
        buyType: BuyType,
        price: ConfiguredPrice
    ): BuyStatus {
        val cost = amount.toDouble() * item.buyMultiplier(buyType, player)
        val conditions = item.buyConditions(buyType)
        val conditionsMet = conditions.areMet(player.toDispatcher(), EmptyProvidedHolder)

        if (!conditionsMet && price.canAfford(player, cost)) {
            conditions.areMetAndTrigger(TriggerData(player = player).dispatch(player.toDispatcher()))
        }

        val bought = item.item

        return when {
            !conditionsMet -> BuyStatus.MISSING_REQUIREMENTS
            !price.canAfford(player, cost) -> BuyStatus.CANNOT_AFFORD
            bought != null && settings.rejectFullInventory && !hasInventoryRoom(player, bought.getItem(), amount) ->
                BuyStatus.INVENTORY_FULL
            else -> BuyStatus.ALLOW
        }
    }

    /** Makes [player] pay for and receive [order]. Does nothing if the amount is out of range. */
    fun buy(player: Player, order: BuyOrder) {
        val item = order.item
        val amount = order.amount
        val inRange = if (order.bypassLimits) amount >= 1 else amount in 1..item.getMaxBuysAtOnce(player)
        if (!inRange) {
            return
        }

        val basePrice = checkNotNull(item.getBuyPrice(order.type)) { "${item.id} has no ${order.type} price" }
        val event = ItemBuyEvent(player, item, order.type, amount, basePrice.price) { price ->
            payAmount(order, player, price.getValue(player))
        }
        events.dispatch(event)

        event.price.pay(player, event.payAmount)

        item.item?.let { bought ->
            val queue = DropQueue(player).forceTelekinesis()
            repeat(amount) { queue.addItem(bought.getItem()) }
            queue.push()
        }

        item.triggerBuyEffects(player, amount, basePrice.getValue(player) * amount)
        item.counters.recordBuy(player, amount)

        order.venue?.announcePurchase(player, item.displayName, amount)
        order.venue?.buySound?.playTo(player)
    }

    private fun payAmount(order: BuyOrder, player: Player, baseValue: Double): Double {
        val amount = order.amount.toDouble()
        val override = order.priceOverride ?: return amount * order.item.buyMultiplier(order.type, player)
        return if (baseValue > 0) amount * (override / baseValue) else 0.0
    }

    private fun limitStatus(item: ShopItem, player: Player, amount: Int): BuyStatus? = when {
        item.bought.total(player) + amount > item.buyLimit -> BuyStatus.BOUGHT_TOO_MANY
        item.bought.global() + amount > item.globalBuyLimit -> BuyStatus.GLOBAL_BOUGHT_TOO_MANY
        amount < 1 -> BuyStatus.CANNOT_BUY
        amount > item.maxAtOnce -> BuyStatus.TOO_MANY_AT_ONCE
        else -> null
    }

    private fun hasInventoryRoom(player: Player, itemStack: ItemStack, amount: Int): Boolean {
        val simulated = Bukkit.createInventory(null, player.inventory.storageContents.size)
        simulated.contents = player.inventory.storageContents.clone()

        val toAdd = itemStack.clone()
        toAdd.amount *= amount

        return simulated.addItem(toAdd).isEmpty()
    }
}
