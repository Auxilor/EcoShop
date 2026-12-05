package com.willfp.ecoshop.history.integration

import com.willfp.ecoshop.api.event.EcoShopBuyEvent
import com.willfp.ecoshop.history.service.ShopLogger
import com.willfp.ecoshop.items.integration.ShopItemSettings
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

        logger.log(
            player = event.player.name,
            type = "BUY",
            itemId = event.shopItem.id,
            amount = event.amount,
            price = event.value * event.payAmount
        )
    }
}
