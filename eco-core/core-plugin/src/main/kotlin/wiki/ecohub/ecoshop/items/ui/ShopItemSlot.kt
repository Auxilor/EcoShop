package wiki.ecohub.ecoshop.items.ui

import wiki.ecohub.ecoshop.api.item.BuyStatus
import wiki.ecohub.ecoshop.api.item.BuyType
import wiki.ecohub.ecoshop.api.item.SellStatus
import wiki.ecohub.ecoshop.core.menu.parentShop
import wiki.ecohub.ecoshop.core.text.replaceIn
import wiki.ecohub.ecoshop.items.model.configKey
import wiki.ecohub.ecoshop.items.service.BuyOrder
import wiki.ecohub.ecoshop.items.service.ShopItem
import wiki.ecohub.ecoshop.items.service.buyMultiplier
import wiki.ecohub.ecoshop.items.service.getBuyPrice
import wiki.ecohub.ecoshop.items.service.getBuysLeft
import wiki.ecohub.ecoshop.items.service.getDisplay
import wiki.ecohub.ecoshop.items.service.getMaxBuysAtOnce
import wiki.ecohub.ecoshop.items.service.getSellsLeft
import wiki.ecohub.ecoshop.items.service.sellMultiplier
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.item.modify
import wiki.ecohub.modules.menus.helper.onLeftClick
import wiki.ecohub.modules.menus.helper.onRightClick
import wiki.ecohub.modules.menus.helper.onShiftLeftClick
import wiki.ecohub.modules.menus.helper.onShiftRightClick
import wiki.ecohub.modules.menus.helper.slot
import wiki.ecohub.modules.menus.menu.Menu
import wiki.ecohub.modules.menus.slot.CustomSlot
import wiki.ecohub.ui.text.formatEco

class ShopItemSlot(
    item: ShopItem,
    private val context: ItemMenuContext,
    menus: ShopItemMenus
) : CustomSlot() {
    private val slot = slot(extractItemStack(item)) {
        fun handleMainBuyClick(player: Player, menu: Menu, buyType: BuyType) {
            val status = context.buying.status(item, player, 1, buyType)

            val buyDisplayMultiplier = item.buyMultiplier(buyType, player)
            if (status != BuyStatus.ALLOW) {
                player.sendMessage(
                    context.plugin.langYml.getMessage("buy-status.${status.configKey}")
                        .replace(
                            oldValue = "%price%",
                            newValue = item.getBuyPrice(buyType).getDisplay(player, buyDisplayMultiplier)
                        )
                )
            } else {
                if (item.getMaxBuysAtOnce(player) == 1) {
                    context.buying.buy(player, BuyOrder(item, buyType, 1, menu.parentShop[player]))

                    player.sendMessage(
                        context.plugin.langYml.getMessage("bought-item")
                            .replace(oldValue = "%item%", newValue = item.displayName)
                            .replace(
                                oldValue = "%price%",
                                newValue = item.getBuyPrice(buyType)?.getDisplay(player, buyDisplayMultiplier).orEmpty()
                            )
                    )
                } else {
                    menu.parentShop[player]?.clickSound?.playTo(player)
                    menus.buyMenu(item, buyType).open(player, menu)
                }
            }
        }

        fun handleQuickBuyClick(player: Player, menu: Menu, buyType: BuyType) {
            val status = context.buying.status(item, player, item.buyAmount, buyType)

            val quickBuyDisplayMultiplier = item.buyMultiplier(buyType, player)
            if (status != BuyStatus.ALLOW) {
                player.sendMessage(
                    context.plugin.langYml.getMessage("buy-status.${status.configKey}")
                        .replace(
                            oldValue = "%price%",
                            newValue = item.getBuyPrice(buyType).getDisplay(
                                player,
                                item.buyAmount * quickBuyDisplayMultiplier
                            )
                        )
                )
            } else {
                context.buying.buy(player, BuyOrder(item, buyType, item.buyAmount, menu.parentShop[player]))

                player.sendMessage(
                    context.plugin.langYml.getMessage("bought-item-multiple")
                        .replace(oldValue = "%amount%", newValue = item.buyAmount.toString())
                        .replace(oldValue = "%item%", newValue = item.displayName)
                        .replace(
                            oldValue = "%price%",
                            newValue = item.getBuyPrice(buyType).getDisplay(
                                player,
                                item.buyAmount * quickBuyDisplayMultiplier
                            )
                        )
                )
            }
        }

        onLeftClick { player, _, _, menu -> handleMainBuyClick(player, menu, BuyType.NORMAL) }

        onShiftLeftClick { player, _, _, menu -> handleQuickBuyClick(player, menu, BuyType.NORMAL) }

        onRightClick { player, _, _, menu ->
            if (item.hasAltBuy) {
                handleMainBuyClick(player, menu, BuyType.ALT)
            } else {
                val status = context.sales.currentStatus(item, player)

                if (status != SellStatus.ALLOW) {
                    player.sendMessage(
                        context.plugin.langYml.getMessage("sell-status.${status.configKey}")
                    )
                } else {
                    menu.parentShop[player]?.clickSound?.playTo(player)
                    menus.sellMenu(item).open(player, menu)
                }
            }
        }

        onShiftRightClick { player, _, _, menu ->
            if (item.hasAltBuy) {
                handleQuickBuyClick(player, menu, BuyType.ALT)
            } else {
                val status = context.sales.currentStatus(item, player)

                if (status != SellStatus.ALLOW) {
                    player.sendMessage(
                        context.plugin.langYml.getMessage("sell-status.${status.configKey}")
                    )
                } else {
                    val amount = context.sales.amountInInventory(item, player)
                    val cappedAmount = amount
                        .coerceAtMost(item.getSellsLeft(player))
                        .coerceAtMost(item.globalSellLimit - item.sold.global())

                    if (cappedAmount <= 0) {
                        player.sendMessage(
                            context.plugin.langYml.getMessage("sell-status.${SellStatus.SOLD_TOO_MANY.configKey}")
                        )
                    } else {
                        val result = context.sales.sell(item, player, cappedAmount)
                        context.messages.soldItem(player, item.displayName, result)
                    }
                }
            }
        }
    }

    private fun extractItemStack(item: ShopItem): (Player, Menu) -> ItemStack = { player: Player, _: Menu ->
        val itemStack = item.getDisplayItem(player).modify {
            addLoreLines(shopLore(item, player))
        }

        applyPlaceholders(item, player, itemStack)
    }

    private fun shopLore(item: ShopItem, player: Player): List<String> {
        val globalBottomLore = context.plugin.configYml.getSubsection("shop-items.global-bottom-lore")

        return buildList {
            if (item.isBuyable) {
                addAll(buyLore(item, player))
            }

            if (item.isSellable) {
                addAll(
                    context.plugin.langYml.getStrings("sell-price")
                        .replaceIn(
                            token = "%price%",
                            replacement = item.sellPrice.getDisplay(player, item.sellMultiplier(player))
                        )
                )
            }

            if (item.isShowingQuickBuySell) {
                addAll(quickLore(item, player))
            }

            addAll(item.bottomLore.formatEco(player))

            if (item.isBuyable) {
                addAll(globalBottomLore.getStrings("buy").formatEco(player))
            }

            if (item.isSellable) {
                addAll(globalBottomLore.getStrings("sell").formatEco(player))
            }

            addAll(globalBottomLore.getStrings("always").formatEco(player))
        }
    }

    private fun buyLore(item: ShopItem, player: Player): List<String> {
        val playerBuysLeft = item.getBuysLeft(player)
        val status = context.buying.status(item, player, 1, BuyType.NORMAL)
        val buyPriceDisplay = item.buyPrice.getDisplay(player, item.buyMultiplier(BuyType.NORMAL, player))
        val lang = context.plugin.langYml

        return when {
            status == BuyStatus.MISSING_REQUIREMENTS || status == BuyStatus.NO_PERMISSION -> {
                lang.getStrings("lore.${status.configKey}")
            }

            playerBuysLeft == 0 -> {
                lang.getStrings("cant-buy-again")
            }

            item.hasAltBuy -> {
                lang.getStrings("dual-buy-price")
                    .replaceIn(token = "%price%", replacement = buyPriceDisplay)
                    .replaceIn(
                        token = "%alt_price%",
                        replacement = item.altBuyPrice.getDisplay(player, item.buyMultiplier(BuyType.ALT, player))
                    )
            }

            else -> {
                lang.getStrings(if (playerBuysLeft == 1) "one-buy-price" else "buy-price")
                    .replaceIn(token = "%price%", replacement = buyPriceDisplay)
            }
        }
    }

    private fun quickLore(item: ShopItem, player: Player): List<String> = buildList {
        if (item.isBuyable && item.getMaxBuysAtOnce(player) > item.buyAmount) {
            addAll(quickBuyLore(item, player))
        }

        if (item.isSellable) {
            addAll(context.plugin.langYml.getStrings("quick-sell"))
            addAll(context.plugin.configYml.getStrings("shop-items.global-bottom-lore.sell").formatEco(player))
        }
    }

    private fun quickBuyLore(item: ShopItem, player: Player): List<String> {
        val lang = context.plugin.langYml
        val amount = item.buyAmount.toString()

        return if (item.hasAltBuy) {
            val price = item.buyPrice.getDisplay(player, item.buyAmount * item.buyMultiplier(BuyType.NORMAL, player))
            val altPrice = item.altBuyPrice.getDisplay(player, item.buyAmount * item.buyMultiplier(BuyType.ALT, player))

            lang.getStrings("quick-buy-alt-present")
                .replaceIn(token = "%price%", replacement = price)
                .replaceIn(token = "%amount%", replacement = amount) +
                lang.getStrings("quick-buy-alt")
                    .replaceIn(token = "%price%", replacement = altPrice)
                    .replaceIn(token = "%amount%", replacement = amount)
        } else {
            lang.getStrings("quick-buy").replaceIn(token = "%amount%", replacement = amount)
        }
    }

    private fun applyPlaceholders(item: ShopItem, player: Player, itemStack: ItemStack): ItemStack {
        val meta = itemStack.itemMeta

        @Suppress("DEPRECATION")
        meta?.setDisplayName(item.displayName.formatEco(player))

        @Suppress("DEPRECATION")
        val lore = meta?.lore.orEmpty()
            .replaceIn("%playerbuys%", item.bought.total(player))
            .replaceIn(token = "%playerlimit%", replacement = context.text.limit(item.buyLimit))
            .replaceIn("%globalbuys%", item.bought.global())
            .replaceIn(token = "%globallimit%", replacement = context.text.limit(item.globalBuyLimit))
            .replaceIn("%playersells%", item.sold.total(player))
            .replaceIn(token = "%playerselllimit%", replacement = context.text.limit(item.sellLimit))
            .replaceIn("%globalsells%", item.sold.global())
            .replaceIn(token = "%globalselllimit%", replacement = context.text.limit(item.globalSellLimit))

        @Suppress("DEPRECATION")
        meta?.lore = lore
        itemStack.itemMeta = meta
        return itemStack
    }

    init {
        init(slot)
    }
}
