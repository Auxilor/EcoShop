package wiki.ecohub.ecoshop.api.sell

import wiki.ecohub.ecoshop.api.item.SellStatus
import wiki.ecohub.ecoshop.api.item.ShopItem
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack

/** Selling to the shop. Every sale fires `EcoShopSellEvent` and counts towards the limits. */
interface SellingManager {
    /** If [player] can sell [amount] of [item] from their inventory, and why not when they cannot. */
    fun getSellStatus(player: Player, item: ShopItem, amount: Int): SellStatus

    /** If [player] can sell [itemStack]: it matches a sellable shop item and they may sell it. */
    fun isSellable(player: Player, itemStack: ItemStack): Boolean

    /**
     * [player] sells [amount] of [item] from their inventory, as the sell menu does.
     *
     * @return How many were sold; 0 when the item is not loaded.
     */
    fun sellItem(player: Player, item: ShopItem, amount: Int): Int

    /**
     * [player] sells all of [itemStack], as `/sell hand` does with the held item.
     *
     * @return False, with nothing sold, when the stack cannot be sold.
     */
    fun sellStack(player: Player, itemStack: ItemStack): Boolean

    /**
     * [player] sells everything sellable in their inventory, as `/sell all` does; [source] is
     * what the sale is logged and evented as.
     *
     * @return How many items were sold.
     */
    fun sellInventory(player: Player, source: SellSource): Int

    /** The sell GUI, as `/sell` opens. */
    fun openSellMenu(player: Player)

    /**
     * What [request] would sell and pay, without selling. Prices use dynamic pricing and the
     * player's sell multipliers.
     */
    fun quote(request: SaleRequest): SaleQuote

    /**
     * Sells what [quote] priced through the full pipeline: pays, takes the items, fires
     * `EcoShopSellEvent`, runs the sell effects and counts the sale towards the limits.
     *
     * @return What was sold. Nothing is sold when the quote has no player or did not come from
     * [quote], and a line is skipped when its stacks changed since it was quoted.
     */
    fun sell(quote: SaleQuote): SaleResult
}
