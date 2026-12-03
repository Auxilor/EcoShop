package com.willfp.ecoshop.shop.gui

import com.willfp.ecoshop.plugin
import com.willfp.ecoshop.shop.ShopItem
import com.willfp.ecoshop.shop.kickBack
import com.willfp.ecoshop.shop.openAndStack
import org.bukkit.entity.Player
import wiki.ecohub.modules.menus.addCustomSlots
import wiki.ecohub.modules.menus.component.ConfigButton
import wiki.ecohub.modules.menus.component.addComponent
import wiki.ecohub.modules.menus.getGUIRows
import wiki.ecohub.modules.menus.getSlotLocations
import wiki.ecohub.modules.menus.menu
import wiki.ecohub.modules.menus.menu.Menu
import wiki.ecohub.modules.menus.setMask
import wiki.ecohub.modules.menus.slot.Slot

/** Key is buy or sell, slot is the actual slot given the amount of stacks. */
class MoreMenu(
    val item: ShopItem,
    private val key: String,
    val slotBuilder: (amount: Int, stacks: Int) -> Slot,
) {
    private val menu = menu(plugin.configYml.getGUIRows("$key-more")) {
        setTitle(
            plugin.configYml.getFormattedString("$key-more.title")
                .replace("%item%", item.displayName)
        )

        allowChangingHeldItem()

        setMask(plugin.configYml, "$key-more")

        // Command/effect-only items have no item, so fall back to the display item's stack size.
        val stackSize = (item.item?.getItem() ?: item.displayItem).maxStackSize.takeIf { it > 0 } ?: 64

        for (config in plugin.configYml.getSubsections("$key-more.amounts")) {
            val stacks = config.getInt("stacks")
            val amount = stacks * stackSize

            for (location in config.getSlotLocations()) {
                setSlot(row = location.row, column = location.column, slot = slotBuilder(amount, stacks))
            }
        }

        addComponent(
            ConfigButton(plugin.configYml.getSubsection("$key-more.back")) { player, _, _, menu ->
                menu.kickBack(player)
            }
        )

        addCustomSlots(plugin.configYml, "$key-more")
    }

    fun open(player: Player, previousMenu: Menu) {
        menu.openAndStack(player, previousMenu)
    }
}
