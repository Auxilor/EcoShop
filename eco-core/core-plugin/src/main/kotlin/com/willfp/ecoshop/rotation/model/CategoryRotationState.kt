package com.willfp.ecoshop.rotation.model

import org.bukkit.configuration.file.YamlConfiguration
import java.io.File

/**
 * A category's current rotation, saved to disk so it survives restarts.
 *
 * @property categoryId The category this rotation belongs to.
 * @property activeItems The item id in each `r` slot, by slot index; an empty string means the slot is empty.
 * @property nextRotation When the category next rotates, in epoch milliseconds.
 */
data class CategoryRotationState(
    val categoryId: String,
    val activeItems: List<String>,
    val nextRotation: Long
) {
    fun save(dir: File) {
        dir.mkdirs()
        val file = File(dir, "$categoryId.yml")
        val yaml = YamlConfiguration()
        yaml.set("active-items", activeItems)
        yaml.set("next-rotation", nextRotation)
        yaml.save(file)
    }

    companion object {
        fun load(categoryId: String, dir: File): CategoryRotationState {
            val file = File(dir, "$categoryId.yml")
            if (!file.exists()) return CategoryRotationState(categoryId, emptyList(), 0L)
            val yaml = YamlConfiguration.loadConfiguration(file)
            return CategoryRotationState(
                categoryId = categoryId,
                activeItems = yaml.getStringList("active-items"),
                nextRotation = yaml.getLong("next-rotation", 0L)
            )
        }
    }
}
