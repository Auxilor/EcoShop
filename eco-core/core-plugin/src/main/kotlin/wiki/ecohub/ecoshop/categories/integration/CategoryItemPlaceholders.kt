package wiki.ecohub.ecoshop.categories.integration

import wiki.ecohub.ecoshop.api.item.BuyType
import wiki.ecohub.ecoshop.categories.service.ShopCategory
import wiki.ecohub.ecoshop.core.placeholders.PlaceholderSource
import wiki.ecohub.ecoshop.items.service.ShopItem
import wiki.ecohub.ecoshop.items.service.buyMultiplier
import wiki.ecohub.ecoshop.items.service.getBuysLeft
import wiki.ecohub.ecoshop.items.service.getSellsLeft
import wiki.ecohub.ecoshop.items.service.sellMultiplier
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.price.ConfiguredPrice
import wiki.ecohub.ui.placeholder.Placeholder
import wiki.ecohub.ui.placeholder.type.PlayerPlaceholder
import wiki.ecohub.ui.placeholder.type.PlayerlessPlaceholder

/** `%ecoshop_<category>_<item>_<value>%` for the prices, limits and counts of every shop item. */
class CategoryItemPlaceholders(
    private val categories: () -> Collection<ShopCategory>
) : PlaceholderSource {
    override fun externalPlaceholders(plugin: EcoPlugin): List<Placeholder> =
        categories().flatMap { category ->
            category.items.flatMap { item ->
                val prefix = "${category.id}_${item.id}"
                val perPlayer = playerValues(item).map { (suffix, value) ->
                    PlayerPlaceholder(plugin, "${prefix}_$suffix", value)
                }
                val serverWide = serverValues(item).map { (suffix, value) ->
                    PlayerlessPlaceholder(plugin, "${prefix}_$suffix", value)
                }
                perPlayer + serverWide
            }
        }

    private fun playerValues(item: ShopItem): List<Pair<String, (Player) -> String>> =
        priceValues("buy", { item.buyPrice }) { item.buyMultiplier(BuyType.NORMAL, it) } +
            priceValues("alt_buy", { item.altBuyPrice }) { item.buyMultiplier(BuyType.ALT, it) } +
            priceValues("sell", { item.sellPrice }) { item.sellMultiplier(it) } +
            listOf(
                "buy_amount" to { player -> item.bought.total(player).toString() },
                "buy_remaining" to { player -> item.getBuysLeft(player).toString() },
                "sell_amount" to { player -> item.sold.total(player).toString() },
                "sell_remaining" to { player -> item.getSellsLeft(player).toString() }
            )

    private fun priceValues(
        key: String,
        price: () -> ConfiguredPrice?,
        multiplier: (Player) -> Double
    ): List<Pair<String, (Player) -> String>> = listOf(
        "${key}_base" to { player -> price()?.run { getValue(player).toString() } ?: "0" },
        "${key}_base_display" to { player -> price()?.getDisplay(player) ?: "0" },
        "${key}_price" to { player ->
            price()?.run { (getValue(player) * multiplier(player)).toString() } ?: "0"
        },
        "${key}_price_display" to { player -> price()?.getDisplay(player, multiplier(player)) ?: "0" }
    )

    private fun serverValues(item: ShopItem): List<Pair<String, () -> String>> = listOf(
        "buy_limit" to { limitValue(item.buyLimit) },
        "buy_global_limit" to { limitValue(item.globalBuyLimit) },
        "buy_global_amount" to { item.bought.global().toString() },
        "buy_global_remaining" to { remaining(limit = item.globalBuyLimit, used = item.bought.global()) },
        "sell_limit" to { limitValue(item.sellLimit) },
        "sell_global_limit" to { limitValue(item.globalSellLimit) },
        "sell_global_amount" to { item.sold.global().toString() },
        "sell_global_remaining" to { remaining(limit = item.globalSellLimit, used = item.sold.global()) }
    )

    private fun limitValue(limit: Int): String = if (limit == Int.MAX_VALUE) "-1" else limit.toString()

    private fun remaining(limit: Int, used: Int): String =
        if (limit == Int.MAX_VALUE) "-1" else (limit - used).toString()
}
