package wiki.ecohub.ecoshop.items.ui

import wiki.ecohub.ecoshop.core.menu.kickBack
import wiki.ecohub.ecoshop.core.menu.openAndStack
import wiki.ecohub.ecoshop.items.service.ShopItem
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.modules.menus.helper.addCustomSlots
import wiki.ecohub.modules.menus.component.ConfigButton
import wiki.ecohub.modules.menus.component.addComponent
import wiki.ecohub.modules.menus.helper.getGUIRows
import wiki.ecohub.modules.menus.helper.getSlotLocations
import wiki.ecohub.modules.menus.helper.menu
import wiki.ecohub.modules.menus.menu.Menu
import wiki.ecohub.modules.menus.helper.setMask
import wiki.ecohub.modules.menus.slot.Slot

/** Key is buy or sell, slot is the actual slot given the amount of stacks. */
class MoreMenu(
    val item: ShopItem,
    key: String,
    plugin: EcoPlugin,
    val slotBuilder: (amount: Int, stacks: Int) -> Slot,
) {
    private val menu = menu(plugin.configYml.getGUIRows("$key-more")) {
        setTitle(
            plugin.configYml.getFormattedString("$key-more.title")
                .replace(oldValue = "%item%", newValue = item.displayName)
        )

        allowChangingHeldItem()

        setMask(plugin.configYml, "$key-more")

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
