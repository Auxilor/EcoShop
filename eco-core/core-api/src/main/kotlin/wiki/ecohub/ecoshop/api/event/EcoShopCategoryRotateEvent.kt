package wiki.ecohub.ecoshop.api.event

import wiki.ecohub.ecoshop.api.shop.ShopCategory
import org.bukkit.event.Event
import org.bukkit.event.HandlerList

/** Fired after [category] rotates; its `activeRotatingItems` are the newly shown items. */
class EcoShopCategoryRotateEvent(
    /** The category that rotated. */
    val category: ShopCategory
) : Event() {
    override fun getHandlers(): HandlerList = handlerList

    /** Holds the handler list. */
    companion object {
        /** The handlers listening for this event. */
        @JvmStatic
        val handlerList = HandlerList()
    }
}
