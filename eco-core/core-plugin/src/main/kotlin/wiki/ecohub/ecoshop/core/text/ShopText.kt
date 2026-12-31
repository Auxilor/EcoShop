package wiki.ecohub.ecoshop.core.text

import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.stdlib.toNiceString

/** Lang-driven text shared by every slice. */
class ShopText(
    private val plugin: EcoPlugin
) {
    /** The lang `infinite` symbol shown for unlimited values. */
    val infinite: String
        get() = plugin.langYml.getFormattedStringOrNull("infinite") ?: "∞"

    /** [value] for display, with [Int.MAX_VALUE] (unset) shown as [infinite]. */
    fun limit(value: Int): String = if (value == Int.MAX_VALUE) infinite else value.toString()

    /** [value] for display, with a negative value (unlimited) shown as [infinite]. */
    fun count(value: Int): String = if (value < 0) infinite else value.toString()

    /** Joins [parts] with the lang `multiple-format` for their count, e.g. "$120 and 3 Crystals". */
    fun multiple(parts: Collection<String>): String {
        if (!plugin.langYml.has("multiple-format.${parts.size}")) {
            return parts.joinToString("&r&f, &r")
        }

        var base = plugin.langYml.getString("multiple-format.${parts.size}")
        for ((index, element) in parts.withIndex()) {
            base = base.replace(oldValue = $$"$$$index", newValue = element)
        }
        return base
    }
}

/** Every line with [token] replaced by [replacement]. */
fun Collection<String>.replaceIn(token: String, replacement: Any?): List<String> =
    map { it.replace(oldValue = token, newValue = replacement.toNiceString()) }
