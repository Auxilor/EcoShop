package wiki.ecohub.ecoshop.core.menu

import org.bukkit.entity.Player
import wiki.ecohub.game.sound.AbstractPlayableSound
import wiki.ecohub.modules.menus.menu.Menu
import wiki.ecohub.modules.menus.menu.menuStateVar
import wiki.ecohub.modules.menus.menu.popPreviousMenu
import wiki.ecohub.modules.menus.menu.pushPreviousMenu

/** The shop a menu was opened from: its sounds and purchase broadcasts. */
interface ShopVenue {
    val clickSound: AbstractPlayableSound<*>?

    val buySound: AbstractPlayableSound<*>?

    val sellSound: AbstractPlayableSound<*>?

    /** Broadcasts that [player] bought [amount] of [itemName], if this shop broadcasts purchases. */
    fun announcePurchase(player: Player, itemName: String, amount: Int)
}

/** The shop each player opened this menu from. */
val Menu.parentShop by menuStateVar<ShopVenue>("parent-shop")

fun Menu.openWithParentShop(player: Player, from: Menu) {
    val parent = from.parentShop[player]
    this.open(player)
    this.parentShop[player] = parent
}

fun Menu.openAndStack(player: Player, from: Menu) {
    val parent = from.parentShop[player]
    this.open(player)
    this.pushPreviousMenu(player, from)
    this.parentShop[player] = parent
}

fun Menu.kickBack(player: Player) {
    this.popPreviousMenu(player)?.openWithParentShop(player, this) ?: player.closeInventory()
}
