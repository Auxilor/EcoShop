package wiki.ecohub.ecoshop.sellwands.integration

import wiki.ecohub.ecoshop.core.placeholders.PlaceholderSource
import wiki.ecohub.ecoshop.sellwands.service.SellWandService
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.ui.placeholder.Placeholder
import wiki.ecohub.ui.placeholder.type.PlayerPlaceholder

/** `%ecoshop_sellwand_<id>_period_uses%` for every wand type. */
class SellWandPlaceholders(
    private val wands: SellWandService
) : PlaceholderSource {
    override fun externalPlaceholders(plugin: EcoPlugin): List<Placeholder> = wands.all().map { wand ->
        PlayerPlaceholder(plugin, "sellwand_${wand.id}_period_uses") { player ->
            wands.seller.limiter.periodUses(player, wand.limits).toString()
        }
    }
}
