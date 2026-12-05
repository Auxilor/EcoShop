package com.willfp.ecoshop.categories.service

import com.willfp.ecoshop.categories.model.CategoryLayout
import com.willfp.ecoshop.items.service.ShopItem
import com.willfp.ecoshop.rotation.service.RotationScheduler
import wiki.ecohub.config.Config

/** A category from `categories/<id>.yml`: its items, their layout and its rotation. */
class ShopCategory(
    val id: String,
    val config: Config,
    val items: List<ShopItem>,
    val layout: CategoryLayout,
    /** Non-null only if rotation is enabled. */
    val scheduler: RotationScheduler?
) {
    /** The permission needed to open this category, if any. */
    val permission: String? = config.getStringOrNull("permission")

    /** Whether players are told when this category rotates. */
    val broadcastOnRotate: Boolean = config.getBoolOrNull("rotation.broadcast-message") != false

    /** Saves the rotation state and stops rotating. */
    fun stopRotation() {
        scheduler?.persist()
        scheduler?.stop()
    }
}
