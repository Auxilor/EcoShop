package wiki.ecohub.ecoshop.api.event

import wiki.ecohub.ecoshop.api.item.ShopItem
import wiki.ecohub.ecoshop.api.sell.SellSource
import org.bukkit.entity.Player
import org.bukkit.event.HandlerList
import org.bukkit.event.player.PlayerEvent
import org.bukkit.inventory.ItemStack

/** Fired before [player] is paid for [amount] of [shopItem], once per shop item in a sale. */
abstract class EcoShopSellEvent(
    player: Player,
    override val shopItem: ShopItem,
    /** The item stack being sold. */
    val item: ItemStack,
    /** How many units are sold. */
    val amount: Int,
    /** Where the sale came from. */
    val source: SellSource
) : PlayerEvent(player), ShopEvent {
    /** The payout multiplier. Wand and chest settings may ignore it. */
    var multiplier: Double = 1.0

    /** The value of the price for one unit. */
    abstract val value: Double

    override fun getHandlers(): HandlerList = handlerList

    /** Holds the handler list. */
    companion object {
        /** The handlers listening for this event. */
        @JvmStatic
        val handlerList = HandlerList()
    }
}
