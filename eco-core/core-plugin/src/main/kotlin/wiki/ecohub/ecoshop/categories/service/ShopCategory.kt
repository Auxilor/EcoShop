package wiki.ecohub.ecoshop.categories.service

import wiki.ecohub.ecoshop.api.shop.ShopCategory as ApiShopCategory
import wiki.ecohub.ecoshop.categories.model.CategoryLayout
import wiki.ecohub.ecoshop.items.service.ShopItem
import wiki.ecohub.ecoshop.rotation.service.RotationScheduler
import wiki.ecohub.config.Config

/** A category from `categories/<id>.yml`: its items, their layout and its rotation. */
class ShopCategory(
    override val id: String,
    val config: Config,
    override val items: List<ShopItem>,
    val layout: CategoryLayout,
    /** Non-null only if rotation is enabled. */
    val scheduler: RotationScheduler?
) : ApiShopCategory {
    override val permission: String? = config.getStringOrNull("permission")

    override val isRotating: Boolean
        get() = scheduler != null

    override val activeRotatingItems: List<ShopItem>
        get() = scheduler?.run { state.activeItems }.orEmpty().mapNotNull { itemId -> items.find { it.id == itemId } }

    /** Whether players are told when this category rotates. */
    val broadcastOnRotate: Boolean = config.getBoolOrNull("rotation.broadcast-message") != false

    /** Saves the rotation state and stops rotating. */
    fun stopRotation() {
        scheduler?.persist()
        scheduler?.stop()
    }
}
