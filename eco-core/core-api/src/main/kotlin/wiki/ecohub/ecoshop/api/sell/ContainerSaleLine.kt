package wiki.ecohub.ecoshop.api.sell

import wiki.ecohub.ecoshop.api.item.ShopItem

/** One shop item's part of a container sale: [units] sold for [value] before the event multiplier. */
data class ContainerSaleLine(
    /** The shop item sold. */
    val shopItem: ShopItem,
    /** How many units were sold. */
    val units: Int,
    /** What the units sold for, before the event multiplier. */
    val value: Double
)
