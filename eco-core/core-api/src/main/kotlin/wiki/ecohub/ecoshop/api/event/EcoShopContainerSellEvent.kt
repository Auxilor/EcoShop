package wiki.ecohub.ecoshop.api.event

import wiki.ecohub.ecoshop.api.sell.ContainerSaleLine
import wiki.ecohub.ecoshop.api.sell.SellSource
import org.bukkit.Location
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import org.bukkit.event.Cancellable
import org.bukkit.event.Event
import org.bukkit.event.HandlerList

/**
 * Fired once before a sell wand, the `sell_container` effect or a sell chest sells the container at [location].
 * [actor] is null when the owner is offline. Cancelling it sells nothing.
 */
class EcoShopContainerSellEvent(
    /** The player who owns the container and is paid. */
    val owner: OfflinePlayer,
    /** The online player who triggered the sale, or null when the owner is offline. */
    val actor: Player?,
    /** What sold the container: a wand, the effect or a sell chest. */
    val source: SellSource,
    /** Where the container is. */
    val location: Location,
    /** One line per shop item being sold. */
    val lines: List<ContainerSaleLine>
) : Event(), Cancellable {
    private var cancelled = false

    override fun isCancelled(): Boolean = cancelled

    override fun setCancelled(cancel: Boolean) {
        cancelled = cancel
    }

    override fun getHandlers(): HandlerList = handlerList

    /** Holds the handler list. */
    companion object {
        /** The handlers listening for this event. */
        @JvmStatic
        val handlerList = HandlerList()
    }
}
