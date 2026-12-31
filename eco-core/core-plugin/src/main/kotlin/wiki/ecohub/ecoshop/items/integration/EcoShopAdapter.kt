package wiki.ecohub.ecoshop.items.integration

import wiki.ecohub.ecoshop.core.event.EventDispatcher
import wiki.ecohub.ecoshop.items.service.ItemSales
import wiki.ecohub.ecoshop.items.service.ItemSellEvent
import wiki.ecohub.ecoshop.items.service.ShopItemService
import wiki.ecohub.ecoshop.items.service.sellMultiplier
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.event.ShopSellEvent
import wiki.ecohub.core.price.Price
import wiki.ecohub.provider.economy.ShopProvider

/** EcoShop as eco's shop provider, so other plugins can price and sell items through it. */
class EcoShopAdapter(
    private val items: ShopItemService,
    private val sales: ItemSales,
    private val events: EventDispatcher
) : ShopProvider {
    private val sellEventAdapter = SellEventAdapter()

    override fun getUnitValue(itemStack: ItemStack, player: Player): Price {
        val factor = items.byStack(itemStack)?.sellMultiplier(player) ?: 1.0
        return DynamicSellPrice(sales.unitSellValue(itemStack, player), factor)
    }

    override fun getListeners(): Collection<Listener> = listOf(sellEventAdapter)

    override fun isSellable(itemStack: ItemStack, player: Player): Boolean = sales.isSellable(itemStack, player)

    /**
     * Fires eco's own sell event for each EcoShop sale and takes its multiplier and price back. EcoShop's price is for
     * one unit and eco's is for the whole sale, so the amount is part of eco's multiplier.
     */
    private inner class SellEventAdapter : Listener {
        @EventHandler
        fun adaptShopSellEvent(event: ItemSellEvent) {
            val ecoEvent = ShopSellEvent(event.player, event.price, event.item, event.amount.toDouble())
            events.dispatch(ecoEvent)

            event.multiplier = ecoEvent.multiplier / event.amount
            event.price = ecoEvent.value
        }
    }
}

private class DynamicSellPrice(
    private val price: Price,
    private val factor: Double
) : Price {
    override fun canAfford(player: Player, multiplier: Double) = price.canAfford(player, multiplier * factor)

    override fun pay(player: Player, multiplier: Double) = price.pay(player, multiplier * factor)

    override fun giveTo(player: Player, multiplier: Double) = price.giveTo(player, multiplier * factor)

    override fun getValue(player: Player, multiplier: Double) = price.getValue(player, multiplier * factor)

    override fun getMultiplier(player: Player) = price.getMultiplier(player)

    override fun setMultiplier(player: Player, multiplier: Double) = price.setMultiplier(player, multiplier)

    override fun getIdentifier(): String = price.getIdentifier()
}
