package wiki.ecohub.ecoshop.items.ui

import wiki.ecohub.ecoshop.core.menu.parentShop
import org.bukkit.entity.Player
import wiki.ecohub.config.Config
import wiki.ecohub.modules.menus.component.GUIComponent
import wiki.ecohub.modules.menus.helper.getConfigItem
import wiki.ecohub.modules.menus.helper.onLeftClick
import wiki.ecohub.modules.menus.helper.slot
import wiki.ecohub.modules.menus.menu.Menu
import wiki.ecohub.modules.menus.menu.menuStateVar
import wiki.ecohub.modules.menus.slot.Slot

val Menu.amountOfItem by menuStateVar(1)

class AmountAdjustSelector(
    private val adjust: Int,
    config: Config,
    private val maxAmount: (Player) -> Int
) : GUIComponent {
    private val slot = slot(config.getConfigItem()) {
        onLeftClick { player, _, _, menu ->
            menu.parentShop[player]?.clickSound?.playTo(player)
            menu.amountOfItem[player] += adjust
        }
    }

    override fun getRows() = 1
    override fun getColumns() = 1

    override fun getSlotAt(row: Int, column: Int, player: Player, menu: Menu): Slot? {
        val currentAmount = menu.amountOfItem[player]

        val adjusted = currentAmount + adjust

        return if (adjusted !in 1..maxAmount(player)) {
            null
        } else {
            slot
        }
    }
}

class AmountSetSelector(
    config: Config,
    private val amount: (Player) -> Int
) : GUIComponent {
    private val slot = slot(config.getConfigItem()) {
        onLeftClick { player, _, _, menu ->
            menu.parentShop[player]?.clickSound?.playTo(player)
            menu.amountOfItem[player] = amount(player)
        }
    }

    override fun getRows() = 1
    override fun getColumns() = 1

    override fun getSlotAt(row: Int, column: Int, player: Player, menu: Menu): Slot? {
        val currentAmount = menu.amountOfItem[player]
        val setAmount = amount(player)

        return if (setAmount < 1 || currentAmount == setAmount) {
            null
        } else {
            slot
        }
    }
}
