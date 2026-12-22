package wiki.ecohub.ecoshop.api.event

import wiki.ecohub.ecoshop.api.item.BuyType
import wiki.ecohub.ecoshop.api.item.ShopItem
import org.bukkit.entity.Player
import org.bukkit.event.HandlerList
import org.bukkit.event.player.PlayerEvent

/** Fired before [player] pays for [amount] of [shopItem] with the [buyType] price. */
abstract class EcoShopBuyEvent(
    player: Player,
    override val shopItem: ShopItem,
    /** Which price is paid: `buy` or `alt-buy`. */
    val buyType: BuyType,
    /** How many times the item is bought. */
    val amount: Int
) : PlayerEvent(player), ShopEvent {
    /** The value of the price for one buy, before dynamic pricing. */
    abstract val value: Double

    /** The multiplier the price is paid with: the amount times dynamic pricing, or the price override. */
    abstract val payAmount: Double

    override fun getHandlers(): HandlerList = handlerList

    /** Holds the handler list. */
    companion object {
        /** The handlers listening for this event. */
        @JvmStatic
        val handlerList = HandlerList()
    }
}
