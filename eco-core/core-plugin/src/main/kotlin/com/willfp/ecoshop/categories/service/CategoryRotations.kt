package com.willfp.ecoshop.categories.service

import com.willfp.ecoshop.api.event.EcoShopCategoryRotateEvent
import com.willfp.ecoshop.core.event.EventDispatcher

/** What happens when a category rotates: the API event, then [redraw] for players and open menus. */
class CategoryRotations(
    private val events: EventDispatcher,
    private val redraw: (ShopCategory) -> Unit
) {
    fun onRotated(category: ShopCategory) {
        events.dispatch(EcoShopCategoryRotateEvent(category))
        redraw(category)
    }
}
