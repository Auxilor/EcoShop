package wiki.ecohub.ecoshop.categories.service

import wiki.ecohub.ecoshop.api.event.EcoShopCategoryRotateEvent
import wiki.ecohub.ecoshop.core.event.EventDispatcher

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
