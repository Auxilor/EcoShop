package com.willfp.ecoshop.libreforge.effects

import com.willfp.ecoshop.api.item.BuyStatus
import com.willfp.ecoshop.api.item.BuyType
import com.willfp.ecoshop.items.service.BuyOrder
import com.willfp.ecoshop.items.service.BuyService
import com.willfp.ecoshop.items.service.ShopItemService
import com.willfp.ecoshop.shops.service.ShopService
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

class EffectBuyItem(
    private val items: ShopItemService,
    private val shops: ShopService,
    private val buying: BuyService
) : Effect<NoCompileData>("buy_item") {
    override val description = "Buys a shop item on the player's behalf, as if they had purchased it through the shop."

    override val categories = setOf("economy")

    override val additionalInfo = listOf(
        "Fails silently if the player can't afford the item or is at its purchase limits, unless bypass-limits is true."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "item",
            message = "You must specify the shop item ID!",
            description = "The ID of the shop item to buy.",
            type = ArgType.STRING
        )
        require(
            name = "type",
            message = "You must specify the buy type (buy or alt_buy)!",
            description = "Which price to buy the item with.",
            type = ArgType.STRING,
            choices = listOf("buy", "alt_buy")
        )
        optional(
            "category",
            description = "If set, the purchase only succeeds if the shop item belongs to this category.",
            type = ArgType.STRING
        )
        optional(
            "amount",
            description = "The number of the item to buy.",
            type = ArgType.EXPRESSION,
            default = "1",
            example = "1 + %level%"
        )
        optional(
            "price",
            description = "Overrides the price charged for the purchase.",
            type = ArgType.EXPRESSION,
            example = "%level% * 100"
        )
        optional(
            "bypass-limits",
            description =
                "If true, ignores purchase limits and affordability, only requiring a price for the buy type.",
            type = ArgType.BOOLEAN,
            default = "false"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false

        val shopItem = items.find(config.getString("item")) ?: return false

        if (config.has("category")) {
            val category = shops.categories.find(config.getString("category")) ?: return false
            if (!category.items.contains(shopItem)) return false
        }

        val buyType = when (config.getString("type").lowercase()) {
            "buy" -> BuyType.NORMAL
            "alt_buy" -> BuyType.ALT
            else -> return false
        }

        val amount = if (config.has("amount")) {
            config.getDoubleFromExpression("amount", data).toInt().coerceAtLeast(1)
        } else {
            1
        }

        val priceOverride = if (config.has("price")) {
            config.getDoubleFromExpression("price", data)
        } else {
            null
        }

        val bypassLimits = config.getBoolOrNull("bypass-limits") == true

        if (!bypassLimits) {
            if (buying.status(shopItem, player, amount, buyType) != BuyStatus.ALLOW) return false
        } else {
            if (shopItem.getBuyPrice(buyType) == null) return false
        }

        buying.buy(
            player,
            BuyOrder(shopItem, buyType, amount, bypassLimits = bypassLimits, priceOverride = priceOverride)
        )

        return true
    }
}
