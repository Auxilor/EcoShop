package wiki.ecohub.ecoshop.sellchests.integration

import wiki.ecohub.ecoshop.core.placeholders.PlaceholderSource
import wiki.ecohub.ecoshop.core.text.ShopText
import wiki.ecohub.ecoshop.sellchests.service.SellChestLimits
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.ui.placeholder.Placeholder
import wiki.ecohub.ui.placeholder.type.PlayerPlaceholder

/** `%ecoshop_sellchest_count%` and `%ecoshop_sellchest_limit%`. */
class SellChestPlaceholders(
    private val limits: SellChestLimits,
    private val text: ShopText
) : PlaceholderSource {
    override fun externalPlaceholders(plugin: EcoPlugin): List<Placeholder> = listOf(
        PlayerPlaceholder(plugin, "sellchest_count") { player -> limits.count(player).toString() },
        PlayerPlaceholder(plugin, "sellchest_limit") { player -> text.count(limits.limitFor(player)) }
    )
}
