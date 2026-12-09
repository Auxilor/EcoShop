package com.willfp.ecoshop.items.ui

import com.willfp.ecoshop.api.item.BuyStatus
import com.willfp.ecoshop.api.item.BuyType
import com.willfp.ecoshop.api.item.SellStatus
import com.willfp.ecoshop.core.menu.parentShop
import com.willfp.ecoshop.core.text.replaceIn
import com.willfp.ecoshop.items.model.configKey
import com.willfp.ecoshop.items.service.BuyOrder
import com.willfp.ecoshop.items.service.ShopItem
import com.willfp.ecoshop.items.service.getDisplay
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.item.modify
import wiki.ecohub.modules.menus.menu.Menu
import wiki.ecohub.modules.menus.onLeftClick
import wiki.ecohub.modules.menus.onRightClick
import wiki.ecohub.modules.menus.onShiftLeftClick
import wiki.ecohub.modules.menus.onShiftRightClick
import wiki.ecohub.modules.menus.slot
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
                        return@onShiftRightClick
                    }

                    val result = context.sales.sell(item, player, cappedAmount)
                    context.messages.soldItem(player, item.displayName, result)
                }
            }
        }
    }

    private fun extractItemStack(item: ShopItem): (Player, Menu) -> ItemStack {
        return { player: Player, _: Menu ->
            val playerBuysLeft = item.getBuysLeft(player)
            val zeroBuysLeftMessage = context.plugin.langYml.getStrings("cant-buy-again")
            val fallbackPriceMessage = if (playerBuysLeft == 1) {
                "one-buy-price"
            } else {
                "buy-price"
            }
            val buyPriceDisplay = item.buyPrice.getDisplay(player, item.buyMultiplier(BuyType.NORMAL, player))
            val altBuyPriceDisplay = item.altBuyPrice.getDisplay(player, item.buyMultiplier(BuyType.ALT, player))
            val altBuyMessage = context.plugin.langYml.getStrings("dual-buy-price")
                .replaceIn(token = "%price%", replacement = buyPriceDisplay)
                .replaceIn(token = "%alt_price%", replacement = altBuyPriceDisplay)
            val status = context.buying.status(item, player, 1, BuyType.NORMAL)
            val itemStack = item.getDisplayItem(player).modify {
                if (item.isBuyable) {
                    addLoreLines(
                        if (status == BuyStatus.MISSING_REQUIREMENTS || status == BuyStatus.NO_PERMISSION) {
                            context.plugin.langYml.getStrings("lore.${status.configKey}")
                        } else {
                            if (playerBuysLeft == 0) {
                                zeroBuysLeftMessage
                            } else {
                                if (item.hasAltBuy) {
                                    altBuyMessage
                                } else {
                                    context.plugin.langYml.getStrings(fallbackPriceMessage)
                                        .replaceIn(token = "%price%", replacement = buyPriceDisplay)
                                }
                            }
                        }
                    )
                }

                if (item.isSellable) {
                    addLoreLines(
                        context.plugin.langYml.getStrings("sell-price")
                            .replaceIn(
                                token = "%price%",
                                replacement = item.sellPrice.getDisplay(player, item.sellMultiplier(player))
                            )
                    )
                }

                if (item.isShowingQuickBuySell) {
                    if (item.isBuyable && item.getMaxBuysAtOnce(player) > item.buyAmount) {
                        if (item.hasAltBuy) {
                            addLoreLines(
                                context.plugin.langYml.getStrings("quick-buy-alt-present")
                                    .replaceIn(
                                        token = "%price%",
                                        replacement = item.buyPrice.getDisplay(
                                            player,
                                            item.buyAmount * item.buyMultiplier(BuyType.NORMAL, player)
                                        )
                                    )
                                    .replaceIn(token = "%amount%", replacement = item.buyAmount.toString())
                            )
                            addLoreLines(
                                context.plugin.langYml.getStrings("quick-buy-alt")
                                    .replaceIn(
                                        token = "%price%",
                                        replacement = item.altBuyPrice.getDisplay(
                                            player,
                                            item.buyAmount * item.buyMultiplier(BuyType.ALT, player)
                                        )
                                    )
                                    .replaceIn(token = "%amount%", replacement = item.buyAmount.toString())
                            )
                        } else {
                            addLoreLines(
                                context.plugin.langYml.getStrings("quick-buy")
                                    .replaceIn(token = "%amount%", replacement = item.buyAmount.toString())
                            )
                        }
                    }

                    if (item.isSellable) {
                        addLoreLines(
                            context.plugin.langYml.getStrings("quick-sell")
                        )

                        addLoreLines(
                            context.plugin.configYml.getStrings("shop-items.global-bottom-lore.sell").formatEco(player)
                        )
                    }
                }

                addLoreLines(
                    item.bottomLore.formatEco(player)
                )

                val globalBottomLore = context.plugin.configYml.getSubsection("shop-items.global-bottom-lore")

                if (item.isBuyable) {
                    addLoreLines(globalBottomLore.getStrings("buy").formatEco(player))
                }

                if (item.isSellable) {
                    addLoreLines(globalBottomLore.getStrings("sell").formatEco(player))
                }

                addLoreLines(globalBottomLore.getStrings("always").formatEco(player))
            }

            val meta = itemStack.itemMeta

            @Suppress("DEPRECATION")
            meta?.setDisplayName(item.displayName.formatEco(player))

            @Suppress("DEPRECATION")
            val lore = (meta?.lore ?: emptyList())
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
            itemStack
        }
    }

    init {
        init(slot)
    }

}
