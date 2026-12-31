package wiki.ecohub.ecoshop.api.event

import wiki.ecohub.ecoshop.api.item.ShopItem

/** An event about one shop item being bought or sold. */
interface ShopEvent {
    /** The shop item being bought or sold. */
    val shopItem: ShopItem
}
