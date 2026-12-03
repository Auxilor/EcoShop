package com.willfp.ecoshop.shop.gui

import com.willfp.ecoshop.plugin
import com.willfp.ecoshop.shop.BuyStatus
import com.willfp.ecoshop.shop.BuyType
import com.willfp.ecoshop.shop.ShopItem
import com.willfp.ecoshop.shop.configKey
import com.willfp.ecoshop.shop.getDisplay
import com.willfp.ecoshop.shop.kickBack
import com.willfp.ecoshop.shop.openAndStack
import com.willfp.ecoshop.shop.parentShop
import org.bukkit.entity.Player
import wiki.ecohub.game.item.modify
import wiki.ecohub.modules.menus.addCustomSlots
import wiki.ecohub.modules.menus.component.ConfigButton
import wiki.ecohub.modules.menus.component.addComponent
import wiki.ecohub.modules.menus.getConfigItem
import wiki.ecohub.modules.menus.getGUIRows
import wiki.ecohub.modules.menus.getSlotLocations
import wiki.ecohub.modules.menus.menu
import wiki.ecohub.modules.menus.menu.Menu
import wiki.ecohub.modules.menus.onLeftClick
import wiki.ecohub.modules.menus.setMask
import wiki.ecohub.modules.menus.slot
import kotlin.math.min

class BuyMenu(
    val item: ShopItem,
    private val buyType: BuyType
) {
    private val buyMoreMenu = MoreMenu(item, "buy") { amount, stacks ->
        slot({ player, _ ->
            item.displayItem
                .modify {
                    setAmount(stacks)
                    setDisplayName(
                        plugin.configYml.getString("buy-more.item-name")
                            .replace("%stacks%", stacks.toString())
                    )
                    addLoreLines(
                        plugin.langYml.getStrings("confirm-buy-price")
                            .replaceIn("%price%", item.getBuyPrice(buyType).getDisplay(player, amount * item.getEffectiveBuyMultiplier(buyType, player)))
                            .replaceIn("%amount%", amount.toString())
                    )
                }
        }) {
            onLeftClick { player, _, _, menu ->
                val status = item.getBuyStatus(player, amount, buyType)
                val buyDisplayMultiplier = item.getEffectiveBuyMultiplier(buyType, player)

                if (status == BuyStatus.ALLOW) {
                    item.buy(
                        player,
                        amount,
                        buyType,
                        shop = menu.parentShop[player]
                    )

                    player.sendMessage(
                        plugin.langYml.getMessage("bought-item-multiple")
                            .replace("%amount%", amount.toString())
                            .replace("%item%", item.displayName)
                            .replace("%price%", item.getBuyPrice(buyType).getDisplay(player, amount * buyDisplayMultiplier))
                    )
                } else {
                    player.sendMessage(
                        plugin.langYml.getMessage("buy-status.${status.configKey}")
                            .replace("%price%", item.getBuyPrice(buyType).getDisplay(player, amount * buyDisplayMultiplier))
                    )
                }
            }
        }
    }

    private val menu = menu(plugin.configYml.getGUIRows("buy-menu")) {
        setTitle(
            plugin.configYml.getFormattedString("buy-menu.title")
                .replace("%item%", item.displayName)
        )

        allowChangingHeldItem()

        setMask(plugin.configYml, "buy-menu")

        for (location in plugin.configYml.getSlotLocations("buy-menu.item")) {
            setSlot(
                row = location.row,
                column = location.column,
                slot = slot { player, menu ->
                    item.displayItem.modify {
                        val amount = menu.amountOfItem[player]

                        setAmount(amount)

                        setDisplayName(item.displayName)

                        addLoreLines(
                            plugin.langYml.getStrings("confirm-buy-price")
                                .replaceIn("%price%", item.getBuyPrice(buyType).getDisplay(player, amount * item.getEffectiveBuyMultiplier(buyType, player)))
                                .replaceIn("%amount%", amount.toString())
                        )
                    }
                }
            )
        }

        addComponent(
            ConfigButton(plugin.configYml.getSubsection("buy-menu.buy-more")) { player, _, _, menu ->
                menu.parentShop[player]?.clickSound?.playTo(player)
                buyMoreMenu.open(player, menu)
            }
        )

        for (config in plugin.configYml.getSubsections("buy-menu.add-buttons")) {
            for (location in config.getSlotLocations()) {
                addComponent(
                    row = location.row,
                    column = location.column,
                    component = AmountAdjustSelector(
                        item,
                        config.getInt("add"),
                        config
                    )
                )
            }
        }

        for (config in plugin.configYml.getSubsections("buy-menu.set-buttons")) {
            for (location in config.getSlotLocations()) {
                addComponent(
                    row = location.row,
                    column = location.column,
                    component = AmountSetSelector(
                        config
                    ) { player ->
                        min(
                            item.getMaxBuysAtOnce(player),
                            item.item?.run { getItem().type.maxStackSize } ?: Int.MAX_VALUE
                        ).coerceAtMost(
                            min(
                                64,
                                config.getInt("set")
                            )
                        )
                    }
                )
            }
        }

        addComponent(
            ConfigButton(plugin.configYml.getSubsection("buy-menu.cancel")) { player, _, _, menu ->
                menu.kickBack(player)
            }
        )

        for (location in plugin.configYml.getSlotLocations("buy-menu.confirm")) {
            setSlot(
                row = location.row,
                column = location.column,
                slot = slot({ player, menu ->
                    plugin.configYml.getSubsection("buy-menu.confirm").getConfigItem().modify {
                        addLoreLines(
                            plugin.langYml.getStrings("confirm-buy-price")
                                .replaceIn("%price%", item.getBuyPrice(buyType).getDisplay(player, menu.amountOfItem[player] * item.getEffectiveBuyMultiplier(buyType, player)))
                                .replaceIn("%amount%", menu.amountOfItem[player].toString())
                        )
                    }
                }) {
                    onLeftClick { player, _, _, menu ->
                        val amount = menu.amountOfItem[player]

                        val status = item.getBuyStatus(player, amount, buyType)
                        val buyDisplayMultiplier = item.getEffectiveBuyMultiplier(buyType, player)

                        if (status == BuyStatus.ALLOW) {
                            item.buy(
                                player,
                                amount,
                                buyType,
                                menu.parentShop[player]
                            )

                            player.sendMessage(
                                plugin.langYml.getMessage("bought-item-multiple")
                                    .replace("%amount%", amount.toString())
                                    .replace("%item%", item.displayName)
                                    .replace("%price%", item.getBuyPrice(buyType).getDisplay(player, amount * buyDisplayMultiplier))
                            )

                            menu.kickBack(player)
                        } else {
                            player.sendMessage(
                                plugin.langYml.getMessage("buy-status.${status.configKey}")
                                    .replace("%price%", item.getBuyPrice(buyType).getDisplay(player, amount * buyDisplayMultiplier))
                            )
                        }
                    }
                }
            )
        }

        addCustomSlots(plugin.configYml, "buy-menu")

        onOpen { player, menu ->
            menu.amountOfItem[player] = item.buyAmount
        }
    }

    fun open(player: Player, previousMenu: Menu) {
        menu.openAndStack(player, previousMenu)
    }
}
