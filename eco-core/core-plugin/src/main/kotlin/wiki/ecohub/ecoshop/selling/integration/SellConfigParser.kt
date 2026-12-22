package wiki.ecohub.ecoshop.selling.integration

import wiki.ecohub.ecoshop.selling.model.SellBypass
import wiki.ecohub.ecoshop.selling.service.CategoryRule
import wiki.ecohub.ecoshop.selling.service.FilterLookup
import wiki.ecohub.ecoshop.selling.service.FilterRule
import wiki.ecohub.ecoshop.selling.service.ItemFilter
import wiki.ecohub.ecoshop.selling.service.MultiplierRule
import wiki.ecohub.ecoshop.selling.service.ShopItemRule
import wiki.ecohub.config.Config

/** Reads the `filters` and `bypass` sections that sell wands, sell chests and the sell_container effect share. */
class SellConfigParser(
    private val lookup: FilterLookup
) {
    /** Reads a `bypass` section; missing keys are false. */
    fun bypass(config: Config) = SellBypass(
        dynamicPricing = config.getBoolOrNull("dynamic-pricing") == true,
        playerLimits = config.getBoolOrNull("player-limits") == true,
        globalLimits = config.getBoolOrNull("global-limits") == true
    )

    /** Reads a `filters` section, passing every rule it drops to [warn]. */
    fun filter(config: Config, allowMultipliers: Boolean, warn: (String) -> Unit): ItemFilter {
        fun rules(key: String) = config.getStrings(key).mapNotNull { validRule(it, key, warn) }

        val shops = config.getStrings("shops").filter { shopId ->
            (lookup.shopCategories(shopId) != null).also { if (!it) warn("Unknown shop '$shopId' in shops") }
        }.toSet()

        val multiplierConfigs = config.getSubsections("multipliers")
        if (!allowMultipliers && multiplierConfigs.isNotEmpty()) {
            warn("Filter multipliers are not supported here and will be ignored")
        }

        val multipliers = if (allowMultipliers) {
            multiplierConfigs.mapNotNull { section ->
                validRule(raw = section.getString("rule"), key = "multipliers", warn = warn)
                    ?.let { rule -> MultiplierRule(rule, section.getDoubleOrNull("multiplier") ?: 1.0) }
            }
        } else {
            emptyList()
        }

        return ItemFilter(
            whitelist = rules("whitelist"),
            blacklist = rules("blacklist"),
            multipliers = multipliers,
            shops = shops,
            lookup = lookup
        )
    }

    private fun validRule(raw: String, key: String, warn: (String) -> Unit): FilterRule? {
        val rule = ItemFilter.parseRule(raw)
        val exists = rule != null && exists(rule)

        if (rule == null) {
            warn("Invalid filter rule '$raw' in $key")
        } else if (!exists) {
            warn("Unknown ${rule.label} '${rule.id}' in $key")
        }

        return rule?.takeIf { exists }
    }

    private fun exists(rule: FilterRule): Boolean = when (rule) {
        is ShopItemRule -> lookup.shopItemExists(rule.id)
        is CategoryRule -> lookup.categoryExists(rule.id)
    }
}
