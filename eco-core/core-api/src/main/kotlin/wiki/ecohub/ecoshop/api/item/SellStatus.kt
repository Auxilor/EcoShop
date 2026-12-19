package wiki.ecohub.ecoshop.api.item

/** If a player can sell a shop item, and why not when they cannot. */
enum class SellStatus {
    /** The item has no sell price. */
    CANNOT_SELL,

    /** The sale would go over the player's `sell.limit`. */
    SOLD_TOO_MANY,

    /** The sale would go over the server's `sell.global-limit`. */
    GLOBAL_SOLD_TOO_MANY,

    /** The player does not have `ecoshop.sell.<id>`. */
    NO_PERMISSION,

    /** The player does not meet the sell conditions. */
    MISSING_REQUIREMENTS,

    /** The player has none of the item. */
    DONT_HAVE_ITEM,

    /** The player has fewer of the item than the amount. */
    DONT_HAVE_ENOUGH,

    /** The player can sell the item. */
    ALLOW
}
