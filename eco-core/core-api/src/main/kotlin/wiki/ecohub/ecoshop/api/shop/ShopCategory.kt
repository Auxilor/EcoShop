package wiki.ecohub.ecoshop.api.shop

import wiki.ecohub.ecoshop.api.item.ShopItem

/** A category from `categories/<id>.yml`. */
interface ShopCategory {
    /** The category's id: the config file name. */
    val id: String

    /** Every item in the category, rotating or not. */
    val items: List<ShopItem>

    /** The permission needed to open the category, or null for none. */
    val permission: String?

    /** If `rotation.enabled` is on and the category has rotation slots. */
    val isRotating: Boolean

    /** The rotating items shown now, in slot order; empty when the category does not rotate. */
    val activeRotatingItems: List<ShopItem>
}
