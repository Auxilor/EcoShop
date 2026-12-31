package wiki.ecohub.ecoshop.items.service

import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player

/** The most times [player] can buy this item at once. */
fun ShopItem.getMaxBuysAtOnce(player: Player): Int = maxAtOnce.coerceAtMost(getBuysLeft(player))

/** Whether this item is out of stock for [player], from their own buy limit or the global one. */
fun ShopItem.isSoldOut(player: OfflinePlayer): Boolean =
    isBuyable && (getBuysLeft(player) <= 0 || bought.global() >= globalBuyLimit)

fun ShopItem.getBuysLeft(player: OfflinePlayer): Int = buyLimit - bought.total(player)

fun ShopItem.getSellsLeft(player: OfflinePlayer): Int = sellLimit - sold.total(player)
