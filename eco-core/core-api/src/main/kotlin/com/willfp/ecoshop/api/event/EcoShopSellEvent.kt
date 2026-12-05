package com.willfp.ecoshop.api.event

import com.willfp.ecoshop.api.item.ShopItem
import com.willfp.ecoshop.api.sell.SellSource
import org.bukkit.entity.Player
import org.bukkit.event.HandlerList
import org.bukkit.event.player.PlayerEvent
import org.bukkit.inventory.ItemStack

/** Fired before [player] is paid for [amount] of [shopItem], once per shop item in a sale. */
abstract class EcoShopSellEvent(
    player: Player,
    override val shopItem: ShopItem,
    val item: ItemStack,
    val amount: Int,
    val source: SellSource
) : PlayerEvent(player), ShopEvent {
    /** The payout multiplier. Wand and chest settings may ignore it. */
    var multiplier: Double = 1.0

    /** The value of the price for one unit. */
    abstract val value: Double

    override fun getHandlers(): HandlerList = handlerList

    companion object {
        @JvmStatic
        val handlerList = HandlerList()
    }
}
