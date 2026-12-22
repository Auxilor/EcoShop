package wiki.ecohub.ecoshop.items.ui

import wiki.ecohub.ecoshop.api.item.BuyStatus
import wiki.ecohub.ecoshop.api.item.BuyType
import wiki.ecohub.ecoshop.core.menu.kickBack
import wiki.ecohub.ecoshop.core.menu.openAndStack
import wiki.ecohub.ecoshop.core.menu.parentShop
import wiki.ecohub.ecoshop.core.text.replaceIn
import wiki.ecohub.ecoshop.items.model.configKey
import wiki.ecohub.ecoshop.items.service.BuyOrder
import wiki.ecohub.ecoshop.items.service.ShopItem
import wiki.ecohub.ecoshop.items.service.buyMultiplier
import wiki.ecohub.ecoshop.items.service.getBuyPrice
import wiki.ecohub.ecoshop.items.service.getDisplay
import wiki.ecohub.ecoshop.items.service.getMaxBuysAtOnce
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

class BuyMenu(
    val item: ShopItem,
    private val buyType: BuyType,
    context: ItemMenuContext
) {
    private val buyMoreMenu = MoreMenu(item, "buy", context.plugin) { amount, stacks ->
        slot({ player, _ ->
            item.displayItem
                .modify {
                    setAmount(stacks)
                    setDisplayName(
                        context.plugin.configYml.getString("buy-more.item-name")
                            .replace(oldValue = "%stacks%", newValue = stacks.toString())
                    )
                    addLoreLines(
                        context.plugin.langYml.getStrings("confirm-buy-price")
                            .replaceIn(
                                token = "%price%",
                                replacement = item.getBuyPrice(buyType).getDisplay(
                                    player,
                                    amount * item.buyMultiplier(buyType, player)
                                )
                            )
                            .replaceIn(token = "%amount%", replacement = amount.toString())
                    )
                }
        }) {
            onLeftClick { player, _, _, menu ->
                val status = context.buying.status(item, player, amount, buyType)
                val buyDisplayMultiplier = item.buyMultiplier(buyType, player)

                if (status == BuyStatus.ALLOW) {
                    context.buying.buy(player, BuyOrder(item, buyType, amount, menu.parentShop[player]))

                    player.sendMessage(
                        context.plugin.langYml.getMessage("bought-item-multiple")
                            .replace(oldValue = "%amount%", newValue = amount.toString())
                            .replace(oldValue = "%item%", newValue = item.displayName)
                            .replace(
                                oldValue = "%price%",
                                newValue = item.getBuyPrice(buyType).getDisplay(player, amount * buyDisplayMultiplier)
                            )
                    )
                } else {
                    player.sendMessage(
                        context.plugin.langYml.getMessage("buy-status.${status.configKey}")
                            .replace(
                                oldValue = "%price%",
                                newValue = item.getBuyPrice(buyType).getDisplay(player, amount * buyDisplayMultiplier)
                            )
                    )
                }
            }
        }
    }

    private val menu = menu(context.plugin.configYml.getGUIRows("buy-menu")) {
        setTitle(
            context.plugin.configYml.getFormattedString("buy-menu.title")
                .replace(oldValue = "%item%", newValue = item.displayName)
        )

        allowChangingHeldItem()

        setMask(context.plugin.configYml, "buy-menu")

        for (location in context.plugin.configYml.getSlotLocations("buy-menu.item")) {
            setSlot(
                row = location.row,
                column = location.column,
                slot = slot(provider = { player, menu ->
                    item.displayItem.modify {
                        val amount = menu.amountOfItem[player]

                        setAmount(amount)

                        setDisplayName(item.displayName)

                        addLoreLines(
                            context.plugin.langYml.getStrings("confirm-buy-price")
                                .replaceIn(
                                    token = "%price%",
                                    replacement = item.getBuyPrice(buyType).getDisplay(
                                        player,
                                        amount * item.buyMultiplier(buyType, player)
                                    )
                                )
                                .replaceIn(token = "%amount%", replacement = amount.toString())
                        )
                    }
                })
            )
        }

        addComponent(
            ConfigButton(context.plugin.configYml.getSubsection("buy-menu.buy-more")) { player, _, _, menu ->
                menu.parentShop[player]?.clickSound?.playTo(player)
                buyMoreMenu.open(player, menu)
            }
        )

        for (config in context.plugin.configYml.getSubsections("buy-menu.add-buttons")) {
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

        for (config in context.plugin.configYml.getSubsections("buy-menu.set-buttons")) {
            for (location in config.getSlotLocations()) {
                addComponent(
                    row = location.row,
                    column = location.column,
                    component = AmountSetSelector(
                        config
                    ) { player ->
                        min(
                            a = item.getMaxBuysAtOnce(player),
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
            ConfigButton(context.plugin.configYml.getSubsection("buy-menu.cancel")) { player, _, _, menu ->
                menu.kickBack(player)
            }
        )

        for (location in context.plugin.configYml.getSlotLocations("buy-menu.confirm")) {
            setSlot(
                row = location.row,
                column = location.column,
                slot = slot({ player, menu ->
                    val amount = menu.amountOfItem[player]
                    val multiplier = item.buyMultiplier(buyType, player)
                    val price = item.getBuyPrice(buyType).getDisplay(player, amount * multiplier)
                    val confirm = context.plugin.configYml.getSubsection("buy-menu.confirm")
                    confirm.getConfigItem().modify {
                        addLoreLines(
                            context.plugin.langYml.getStrings("confirm-buy-price")
                                .replaceIn(token = "%price%", replacement = price)
                                .replaceIn(token = "%amount%", replacement = amount.toString())
                        )
                    }
                }) {
                    onLeftClick { player, _, _, menu ->
                        val amount = menu.amountOfItem[player]

                        val status = context.buying.status(item, player, amount, buyType)
                        val buyDisplayMultiplier = item.buyMultiplier(buyType, player)

                        if (status == BuyStatus.ALLOW) {
                            context.buying.buy(player, BuyOrder(item, buyType, amount, menu.parentShop[player]))

                            player.sendMessage(
                                context.plugin.langYml.getMessage("bought-item-multiple")
                                    .replace(oldValue = "%amount%", newValue = amount.toString())
                                    .replace(oldValue = "%item%", newValue = item.displayName)
                                    .replace(
                                        oldValue = "%price%",
                                        newValue = item.getBuyPrice(buyType).getDisplay(
                                            player,
                                            amount * buyDisplayMultiplier
                                        )
                                    )
                            )

                            menu.kickBack(player)
                        } else {
                            player.sendMessage(
                                context.plugin.langYml.getMessage("buy-status.${status.configKey}")
                                    .replace(
                                        oldValue = "%price%",
                                        newValue = item.getBuyPrice(buyType).getDisplay(
                                            player,
                                            amount * buyDisplayMultiplier
                                        )
                                    )
                            )
                        }
                    }
                }
            )
        }

        addCustomSlots(context.plugin.configYml, "buy-menu")

        onOpen { player, menu ->
            menu.amountOfItem[player] = item.buyAmount
        }
    }

    fun open(player: Player, previousMenu: Menu) {
        menu.openAndStack(player, previousMenu)
    }
}
