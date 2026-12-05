package com.willfp.ecoshop.selling.service

import com.willfp.ecoshop.api.item.ShopItem
import com.willfp.ecoshop.api.sell.SellSource
import com.willfp.ecoshop.core.pricing.PriceDynamicConfig
import com.willfp.ecoshop.selling.model.SellBypass
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.price.ConfiguredPrice

/** Everything the sell core needs from a shop item. Implemented by the shop slice's shop item. */
interface SellCandidate : ShopItem {
    val categoryIds: Set<String>
    val sellPrice: ConfiguredPrice?
    val rawSellValueExpression: String?
    val hasSellConditions: Boolean
    val sellLimit: Int
    val globalSellLimit: Int
    val sellDynamicConfig: PriceDynamicConfig?
    val isSellable: Boolean

    fun matchesForSale(itemStack: ItemStack): Boolean
    fun totalSells(player: OfflinePlayer): Int
    fun totalGlobalSells(): Int
    fun dynamicGlobalBuys(): Int
    fun dynamicGlobalSells(): Int
    fun hasSellPermission(player: Player): Boolean
    fun sellConditionsMet(player: Player): Boolean

    /** Base unit value. [player] null means offline: evaluate the raw expression without placeholders. */
    fun baseSellValue(player: Player?): Double
    fun isEconomyPrice(): Boolean

    /** Fires EcoShopSellEvent and returns the resulting event multiplier. */
    fun fireSellEvent(player: Player, stack: ItemStack, units: Int, source: SellSource): Double
    fun triggerSellEffects(player: Player, units: Int)
    fun giveSellPayout(player: Player, multiplier: Double)

    /** Adds [amount] to the player, global and dynamic sell counters, skipping any counter [bypass] turns off. */
    fun recordSell(player: OfflinePlayer, amount: Int, bypass: SellBypass)
}
