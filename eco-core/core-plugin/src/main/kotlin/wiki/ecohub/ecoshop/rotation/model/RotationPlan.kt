package wiki.ecohub.ecoshop.rotation.model

import wiki.ecohub.ecoshop.items.service.ShopItem

/**
 * What a category rotates: the [rotatingItems] drawn into its free `r` slots,
 * the [fixedSlotItems] pinned to one slot each, and how many slots there are.
 */
data class RotationPlan(
    val rotatingItems: List<ShopItem>,
    val fixedSlotItems: Map<Int, ShopItem>,
    val capacity: Int
)
