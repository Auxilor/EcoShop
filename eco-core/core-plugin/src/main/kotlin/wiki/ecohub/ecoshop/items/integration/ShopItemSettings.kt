package wiki.ecohub.ecoshop.items.integration

import wiki.ecohub.core.plugin.EcoPlugin

/** The `shop-items`, `dynamic-pricing` and `logging` settings in config.yml, read live. */
class ShopItemSettings(
    private val plugin: EcoPlugin
) {
    /** The item shown once a shop item is sold out, unless the item sets its own. */
    val soldOutItem: String?
        get() = plugin.configYml.getStringOrNull("shop-items.sold-out-item")

    /** Whether a sold stack must be similar to the shop item, rather than only matching it. */
    val strictMatch: Boolean
        get() = plugin.configYml.getBoolOrNull("shop-items.sell-strict-match") != false

    /** Whether a buy is refused when the bought items would not fit in the inventory. */
    val rejectFullInventory: Boolean
        get() = plugin.configYml.getStringOrNull("shop-items.full-inventory-behaviour") == "reject-sale"

    val registerPermissions: Boolean
        get() = plugin.configYml.getBool("shop-items.register-permissions")

    /** How many units a bulk sale prices at one dynamic price before moving the price. */
    val bulkChunkSize: Int
        get() = plugin.configYml.getIntOrNull("dynamic-pricing.bulk-chunk-size") ?: 64

    val loggingEnabled: Boolean
        get() = plugin.configYml.getBool("logging.enabled")
}
