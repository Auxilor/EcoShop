package wiki.ecohub.ecoshop.api.item

/** If a player can buy a shop item, and why not when they cannot. */
enum class BuyStatus {
    /** The item has no price for the buy type. */
    CANNOT_BUY,

    /** The purchase would go over the player's `buy.limit`. */
    BOUGHT_TOO_MANY,

    /** The purchase would go over the server's `buy.global-limit`. */
    GLOBAL_BOUGHT_TOO_MANY,

    /** The player does not have `ecoshop.buy.<id>`. */
    NO_PERMISSION,

    /** The player does not meet the buy conditions. */
    MISSING_REQUIREMENTS,

    /** The player cannot pay the price. */
    CANNOT_AFFORD,

    /** The player's inventory has no room, and `reject-full-inventory` is on. */
    INVENTORY_FULL,

    /** The amount is over `buy.max-at-once`. */
    TOO_MANY_AT_ONCE,

    /** The player can buy the item. */
    ALLOW
}
