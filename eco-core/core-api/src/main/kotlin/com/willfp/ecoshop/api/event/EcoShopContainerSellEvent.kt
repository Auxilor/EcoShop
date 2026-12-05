package com.willfp.ecoshop.api.event

import com.willfp.ecoshop.api.sell.ContainerSaleLine
import com.willfp.ecoshop.api.sell.SellSource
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
    val owner: OfflinePlayer,
    val actor: Player?,
    val source: SellSource,
    val location: Location,
    val lines: List<ContainerSaleLine>
) : Event(), Cancellable {
    private var cancelled = false

    override fun isCancelled(): Boolean = cancelled

    override fun setCancelled(cancel: Boolean) {
        cancelled = cancel
    }

    override fun getHandlers(): HandlerList = handlerList

    companion object {
        @JvmStatic
        val handlerList = HandlerList()
    }
}
