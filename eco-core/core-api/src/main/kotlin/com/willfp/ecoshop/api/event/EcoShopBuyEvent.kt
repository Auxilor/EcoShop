package com.willfp.ecoshop.api.event

import com.willfp.ecoshop.api.item.BuyType
import com.willfp.ecoshop.api.item.ShopItem
import org.bukkit.entity.Player
import org.bukkit.event.HandlerList
import org.bukkit.event.player.PlayerEvent

/** Fired before [player] pays for [amount] of [shopItem] with the [buyType] price. */
abstract class EcoShopBuyEvent(
    player: Player,
    override val shopItem: ShopItem,
    val buyType: BuyType,
    val amount: Int
) : PlayerEvent(player), ShopEvent {
    /** The value of the price for one buy, before dynamic pricing. */
    abstract val value: Double

    /** The multiplier the price is paid with: the amount times dynamic pricing, or the price override. */
    abstract val payAmount: Double

    override fun getHandlers(): HandlerList = handlerList

    companion object {
        @JvmStatic
        val handlerList = HandlerList()
    }
}
