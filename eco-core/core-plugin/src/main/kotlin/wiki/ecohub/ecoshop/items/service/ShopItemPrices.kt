package wiki.ecohub.ecoshop.items.service

import org.bukkit.entity.Player
import wiki.ecohub.core.price.ConfiguredPrice
import wiki.ecohub.ecoshop.api.item.BuyType
import wiki.ecohub.ecoshop.core.pricing.PriceDynamicConfig

fun ShopItem.getBuyPrice(buyType: BuyType): ConfiguredPrice? = when (buyType) {
    BuyType.ALT -> altBuyPrice
    BuyType.NORMAL -> buyPrice
}

/** Dynamic pricing's factor on the [buyType] price for [player]. */
fun ShopItem.buyMultiplier(buyType: BuyType, player: Player): Double {
    val baseValue = getBuyPrice(buyType)?.getValue(player) ?: return 1.0
    val config = if (buyType == BuyType.ALT) dynamicPricing?.altBuy else dynamicPricing?.buy
    return dynamicFactor(config, baseValue)
}

/** Dynamic pricing's factor on the sell price for [player]. */
fun ShopItem.sellMultiplier(player: Player): Double {
    val baseValue = sellPrice?.getValue(player) ?: return 1.0
    return dynamicFactor(dynamicPricing?.sell, baseValue)
}

private fun ShopItem.dynamicFactor(config: PriceDynamicConfig?, baseValue: Double): Double = pricing.pricer.factor(
    config = config,
    baseValue = baseValue,
    buys = dynamicState.globalBuys(),
    sells = dynamicState.globalSells(),
    warnKey = id
)
