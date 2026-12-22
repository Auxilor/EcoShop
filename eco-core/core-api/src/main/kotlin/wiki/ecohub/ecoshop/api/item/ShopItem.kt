package wiki.ecohub.ecoshop.api.item

/** An item in a category's `items` list. A limit of [UNLIMITED] means no limit. */
interface ShopItem {
    /** The item's id. */
    val id: String

    /** The `name`, or the display item's name, with colour codes. */
    val displayName: String

    /** The ids of the categories the item is listed in. */
    val categoryIds: Set<String>

    /** If the item has a `buy` price. */
    val isBuyable: Boolean

    /** If the item has a `sell` price. */
    val isSellable: Boolean

    /** How many of the item one purchase gives: `buy.amount`. */
    val buyAmount: Int

    /** How many times each player can buy the item: `buy.limit`. */
    val buyLimit: Int

    /** How many times the whole server can buy the item: `buy.global-limit`. */
    val globalBuyLimit: Int

    /** How many each player can sell: `sell.limit`. */
    val sellLimit: Int

    /** How many the whole server can sell: `sell.global-limit`. */
    val globalSellLimit: Int

    /** Holds [UNLIMITED]. */
    companion object {
        /** The limit of an item with no limit. */
        const val UNLIMITED: Int = Int.MAX_VALUE
    }
}
