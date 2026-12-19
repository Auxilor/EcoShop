package wiki.ecohub.ecoshop.selling.service

import wiki.ecohub.ecoshop.api.item.ShopItem
import wiki.ecohub.ecoshop.api.sell.SellSource
import wiki.ecohub.ecoshop.core.pricing.PriceDynamicConfig
import wiki.ecohub.ecoshop.selling.model.SellBypass
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.price.ConfiguredPrice

/** A shop item's sell counters and the dynamic pricing counters a sale reads. */
interface SellCounters {
    fun totalSells(player: OfflinePlayer): Int
    fun totalGlobalSells(): Int
    fun dynamicGlobalBuys(): Int
    fun dynamicGlobalSells(): Int

    /** Adds [amount] to the player, global and dynamic sell counters, skipping any counter [bypass] turns off. */
    fun recordSell(player: OfflinePlayer, amount: Int, bypass: SellBypass)
}

/** What a completed sale does to the seller. */
interface SellPayout {
    /** Fires EcoShopSellEvent and returns the resulting event multiplier. */
    fun fireSellEvent(player: Player, stack: ItemStack, units: Int, source: SellSource): Double
    fun triggerSellEffects(player: Player, units: Int)
    fun giveSellPayout(player: Player, multiplier: Double)
}

/** Everything the sell core needs from a shop item. Implemented by the shop slice's shop item. */
interface SellCandidate : ShopItem, SellCounters, SellPayout {
    val sellPrice: ConfiguredPrice?
    val rawSellValueExpression: String?
    val hasSellConditions: Boolean
    val sellDynamicConfig: PriceDynamicConfig?

    fun matchesForSale(itemStack: ItemStack): Boolean
    fun hasSellPermission(player: Player): Boolean
    fun sellConditionsMet(player: Player): Boolean

    /** Base unit value. [player] null means offline: evaluate the raw expression without placeholders. */
    fun baseSellValue(player: Player?): Double
    fun isEconomyPrice(): Boolean
}
