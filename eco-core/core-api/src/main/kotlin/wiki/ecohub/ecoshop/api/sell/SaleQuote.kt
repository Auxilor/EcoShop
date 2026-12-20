package wiki.ecohub.ecoshop.api.sell

import org.bukkit.inventory.ItemStack
import wiki.ecohub.ecoshop.api.item.ShopItem

/** One shop item's part of a quote. */
data class SaleLine(
    /** The shop item sold. */
    val item: ShopItem,
    /** Copies of the quoted stacks, each at the amount the sale takes from it. */
    val stacks: List<ItemStack>,
    /** How many items are sold. */
    val units: Int,
    /** What the items sell for, in the shop item's own price type, before the sell event multiplier. */
    val value: Double,
    /** [value] when the shop item sells for money, or null when it sells for another price type. */
    val economyValue: Double?
)

/** What a [SaleRequest] would sell, without selling. Sell it with [SellingManager.sell]. */
interface SaleQuote {
    /** The shop items the request sells, one line each. */
    val lines: List<SaleLine>

    /** If some stacks in the request were not sellable, or not all of them could be sold. */
    val hasUnsold: Boolean

    /** If nothing in the request can be sold. */
    val isEmpty: Boolean
        get() = lines.isEmpty()
}

/** What a sale did. */
data class SaleResult(
    /** How many items were sold. */
    val soldUnits: Int,
    /** The money paid, after the sell event multiplier. Other price types are not counted. */
    val economyValue: Double,
    /** Every price paid, formatted for chat, such as "$120 and 3 Crystals". */
    val display: String
)
