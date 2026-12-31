package wiki.ecohub.ecoshop.history.integration

import wiki.ecohub.ecoshop.api.event.EcoShopBuyEvent
import wiki.ecohub.ecoshop.history.service.ShopLogger
import wiki.ecohub.ecoshop.items.integration.ShopItemSettings
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener

/** Logs every buy, once it can no longer change. */
class ShopLogListener(
    private val logger: ShopLogger,
    private val settings: ShopItemSettings
) : Listener {
    @EventHandler(priority = EventPriority.MONITOR)
    fun onBuy(event: EcoShopBuyEvent) {
        if (!settings.loggingEnabled) {
            return
        }

        logger.logBuy(
            player = event.player.name,
            itemId = event.shopItem.id,
            amount = event.amount,
            price = event.value * event.payAmount
        )
    }
}
