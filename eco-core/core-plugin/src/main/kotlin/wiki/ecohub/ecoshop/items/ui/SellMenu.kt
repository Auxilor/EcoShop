package wiki.ecohub.ecoshop.items.ui

import wiki.ecohub.ecoshop.api.item.SellStatus
import wiki.ecohub.ecoshop.core.menu.kickBack
import wiki.ecohub.ecoshop.core.menu.openAndStack
import wiki.ecohub.ecoshop.core.menu.parentShop
import wiki.ecohub.ecoshop.core.text.replaceIn
import wiki.ecohub.ecoshop.items.model.configKey
import wiki.ecohub.ecoshop.items.service.ShopItem
import wiki.ecohub.ecoshop.items.service.getDisplay
import wiki.ecohub.ecoshop.items.service.getSellsLeft
import wiki.ecohub.ecoshop.items.service.sellMultiplier
import org.bukkit.entity.Player
import wiki.ecohub.game.item.modify
import wiki.ecohub.modules.menus.component.ConfigButton
import wiki.ecohub.modules.menus.component.addComponent
import wiki.ecohub.modules.menus.helper.addCustomSlots
import wiki.ecohub.modules.menus.helper.getConfigItem
import wiki.ecohub.modules.menus.helper.getGUIRows
import wiki.ecohub.modules.menus.helper.getSlotLocations
import wiki.ecohub.modules.menus.helper.menu
import wiki.ecohub.modules.menus.helper.onLeftClick
import wiki.ecohub.modules.menus.helper.setMask
import wiki.ecohub.modules.menus.helper.slot
import wiki.ecohub.modules.menus.menu.Menu
import kotlin.math.min

class SellMenu(
    val item: ShopItem,
    context: ItemMenuContext
) {
    private val sellMoreMenu = MoreMenu(item, "sell", context.plugin) { amount, stacks ->
        slot({ player, _ ->
            item.displayItem
                .modify {
                    setAmount(stacks)
                    setDisplayName(
                        context.plugin.configYml.getString("sell-more.item-name")
                            .replace(oldValue = "%stacks%", newValue = stacks.toString())
                    )
                    addLoreLines(
                        context.plugin.langYml.getStrings("confirm-sell-price")
                            .replaceIn(
                                token = "%price%",
                                replacement = item.sellPrice.getDisplay(player, amount * item.sellMultiplier(player))
                            )
                            .replaceIn(token = "%amount%", replacement = amount.toString())
                    )
                }
        }) {
            onLeftClick { player, _, _, menu ->
                val status = context.sales.currentStatus(item, player, amount)

                if (status == SellStatus.ALLOW) {
                    val result = context.sales.sell(item, player, amount, menu.parentShop[player])

                    context.messages.soldItem(player, item.displayName, result)
                } else {
                    player.sendMessage(
                        context.plugin.langYml.getMessage("sell-status.${status.configKey}")
                    )
                }
            }
        }
    }

    private val menu = menu(context.plugin.configYml.getGUIRows("sell-menu")) {
        setTitle(
            context.plugin.configYml.getFormattedString("sell-menu.title")
                .replace(oldValue = "%item%", newValue = item.displayName)
        )

        allowChangingHeldItem()

        setMask(context.plugin.configYml, "sell-menu")

        for (location in context.plugin.configYml.getSlotLocations("sell-menu.item")) {
            setSlot(
                row = location.row,
                column = location.column,
                slot = slot(provider = { player, menu ->
                    item.displayItem.modify {
                        val amount = menu.amountOfItem[player]

                        setAmount(amount)

                        setDisplayName(item.displayName)

                        addLoreLines(
                            context.plugin.langYml.getStrings("confirm-sell-price")
                                .replaceIn(
                                    token = "%price%",
                                    replacement = item.sellPrice.getDisplay(
                                        player,
                                        amount * item.sellMultiplier(player)
                                    )
                                )
                                .replaceIn(token = "%amount%", replacement = amount.toString())
                        )
                    }
                })
            )
        }

        addComponent(
            ConfigButton(context.plugin.configYml.getSubsection("sell-menu.sell-more")) { player, _, _, menu ->
                menu.parentShop[player]?.clickSound?.playTo(player)
                sellMoreMenu.open(player, menu)
            }
        )

        for (config in context.plugin.configYml.getSubsections("sell-menu.add-buttons")) {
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

        for (config in context.plugin.configYml.getSubsections("sell-menu.set-buttons")) {
            for (location in config.getSlotLocations()) {
                addComponent(
                    row = location.row,
                    column = location.column,
                    component = AmountSetSelector(
                        config
                    ) { player ->
                        val maxSellable = min(
                            a = context.sales.amountInInventory(item, player),
                            b = min(
                                a = item.getSellsLeft(player),
                                b = item.globalSellLimit - item.sold.global()
                            )
                        )

                        min(
                            a = maxSellable,
                            b = item.item?.run { getItem().type.maxStackSize } ?: Int.MAX_VALUE
                        ).coerceAtMost(
                            min(
                                a = 64,
                                b = config.getInt("set")
                            )
                        )
                    }
                )
            }
        }

        addComponent(
            ConfigButton(context.plugin.configYml.getSubsection("sell-menu.cancel")) { player, _, _, menu ->
                menu.kickBack(player)
            }
        )

        for (location in context.plugin.configYml.getSlotLocations("sell-menu.confirm")) {
            setSlot(
                row = location.row,
                column = location.column,
                slot = slot({ player, menu ->
                    val amount = menu.amountOfItem[player]
                    val price = item.sellPrice.getDisplay(player, amount * item.sellMultiplier(player))
                    val confirm = context.plugin.configYml.getSubsection("sell-menu.confirm")
                    confirm.getConfigItem().modify {
                        addLoreLines(
                            context.plugin.langYml.getStrings("confirm-sell-price")
                                .replaceIn(token = "%price%", replacement = price)
                                .replaceIn(token = "%amount%", replacement = amount.toString())
                        )
                    }
                }) {
                    onLeftClick { player, _, _, menu ->
                        val amount = menu.amountOfItem[player]

                        val status = context.sales.currentStatus(item, player, amount)

                        if (status == SellStatus.ALLOW) {
                            val result = context.sales.sell(item, player, amount, menu.parentShop[player])

                            context.messages.soldItem(player, item.displayName, result)

                            menu.kickBack(player)
                        } else {
                            player.sendMessage(
                                context.plugin.langYml.getMessage("sell-status.${status.configKey}")
                            )
                        }
                    }
                }
            )
        }

        val sellAllConfig = context.plugin.configYml.getSubsection("sell-menu.sell-all-button")
        if (sellAllConfig.getBool("enabled")) {
            for (location in sellAllConfig.getSlotLocations()) {
                setSlot(
                    row = location.row,
                    column = location.column,
                    slot = slot({ player, _ ->
                        val maxAmount = context.sales.amountInInventory(item, player)
                        val priceDisplay = item.sellPrice
                            ?.getDisplay(player, maxAmount * item.sellMultiplier(player))
                            ?: "0"

                        sellAllConfig.getConfigItem(
                            lore = sellAllConfig.getStrings("lore").map { line ->
                                line.replace(oldValue = "%amount%", newValue = maxAmount.toString())
                                    .replace(oldValue = "%price%", newValue = priceDisplay)
                            }
                        )
                    }) {
                        onLeftClick { player, _, _, menu ->
                            val maxAmount = context.sales.amountInInventory(item, player)
                            val status = context.sales.currentStatus(item, player)

                            when {
                                status != SellStatus.ALLOW -> {
                                    player.sendMessage(
                                        context.plugin.langYml.getMessage("sell-status.${status.configKey}")
                                    )
                                }

                                maxAmount <= 0 -> {
                                    player.sendMessage(context.plugin.langYml.getMessage("no-sellable"))
                                }

                                else -> {
                                    val result = context.sales.sell(item, player, maxAmount, menu.parentShop[player])

                                    if (result.soldUnits > 0) {
                                        context.messages.soldItem(player, item.displayName, result)
                                        menu.kickBack(player)
                                    } else {
                                        player.sendMessage(context.plugin.langYml.getMessage("not-enough"))
                                    }
                                }
                            }
                        }
                    }
                )
            }
        }

        addCustomSlots(context.plugin.configYml, "sell-menu")

        onOpen { player, menu ->
            menu.amountOfItem[player] = 1
        }
    }

    fun open(player: Player, previousMenu: Menu) {
        menu.openAndStack(player, previousMenu)
    }
}
