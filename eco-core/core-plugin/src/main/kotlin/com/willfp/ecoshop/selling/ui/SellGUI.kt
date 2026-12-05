package com.willfp.ecoshop.selling.ui

import com.willfp.ecoshop.api.sell.SellSource
import com.willfp.ecoshop.items.service.ItemSales
import com.willfp.ecoshop.items.service.ShopItemService
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.entity.player.giveOrDrop
import wiki.ecohub.modules.menus.addCustomSlots
import wiki.ecohub.modules.menus.getGUIRows
import wiki.ecohub.modules.menus.menu
import wiki.ecohub.modules.menus.menu.Menu
import wiki.ecohub.modules.menus.menu.MenuLayer
import wiki.ecohub.modules.menus.setMask
import wiki.ecohub.modules.menus.slot
import wiki.ecohub.modules.menus.slot.SlotArea
import wiki.ecohub.modules.menus.slot.getSlotArea

/** The `/sell` menu: items put in it are sold when it closes, and the rest given back. */
class SellGUI(
    private val plugin: EcoPlugin,
    private val items: ShopItemService,
    private val sales: ItemSales
) {
    @Volatile
    private lateinit var menu: Menu

    fun update() {
        val config = plugin.configYml.getSubsection("sell-gui")
        val rows = config.getGUIRows()
        val area = if (config.has("sell-area")) config.getSlotArea("sell-area") else SlotArea(1, 1, rows, 9)

        menu = menu(rows) {
            setTitle(config.getFormattedString("title"))

            allowChangingHeldItem()

            setMask(config)

            for (i in area.row until area.row + area.rows) {
                for (j in area.column until area.column + area.columns) {
                    addComponent(
                        layer = MenuLayer.LOWER,
                        row = i,
                        column = j,
                        component = slot(ItemStack(Material.AIR)) {
                            setCaptive(true)

                            setCaptiveFilter { _, _, itemStack ->
                                if (itemStack == null) return@setCaptiveFilter true

                                items.all().any { shopItem ->
                                    shopItem.matchesForSale(itemStack) && shopItem.isSellable
                                }
                            }
                        }
                    )
                }
            }

            onClose { event, menu ->
                val player = event.player as Player

                val captive = menu.getCaptiveItems(player)

                val unsold = sales.sellAll(captive, player, SellSource.GUI)

                player.giveOrDrop(unsold)
            }

            addCustomSlots(config, "")
        }
    }

    fun open(player: Player) {
        menu.open(player)
    }
}
