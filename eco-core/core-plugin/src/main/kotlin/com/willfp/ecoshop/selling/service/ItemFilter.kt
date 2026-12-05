package com.willfp.ecoshop.selling.service

import org.bukkit.inventory.ItemStack

/** A single filter rule. Higher [specificity] wins when several multiplier rules match. */
sealed interface FilterRule {
    val id: String

    val label: String

    val specificity: Int

    fun matches(candidate: SellCandidate): Boolean
}

data class ShopItemRule(override val id: String) : FilterRule {
    override val label = "shop item"

    override val specificity = 2

    override fun matches(candidate: SellCandidate) = candidate.id == id
}

data class CategoryRule(override val id: String) : FilterRule {
    override val label = "category"

    override val specificity = 1

    override fun matches(candidate: SellCandidate) = id in candidate.categoryIds
}

data class MultiplierRule(val rule: FilterRule, val multiplier: Double)

/** Shop scope, whitelist, blacklist and per-rule multipliers for wand and chest sales. */
class ItemFilter(
    private val whitelist: List<FilterRule>,
    private val blacklist: List<FilterRule>,
    private val multipliers: List<MultiplierRule>,
    private val shops: Set<String> = emptySet(),
    private val lookup: FilterLookup = FilterLookup.None
) {
    val hasMultipliers: Boolean
        get() = multipliers.isNotEmpty()

    fun allows(candidate: SellCandidate, stack: ItemStack): Boolean {
        if (shops.isNotEmpty() && shops.none { inShop(candidate, it) }) {
            return false
        }
        if (blacklist.any { it.matches(candidate) }) {
            return false
        }
        return whitelist.isEmpty() || whitelist.any { it.matches(candidate) }
    }

    fun multiplierFor(candidate: SellCandidate, stack: ItemStack): Double {
        return multipliers
            .filter { it.rule.matches(candidate) }
            .maxByOrNull { it.rule.specificity }
            ?.multiplier ?: 1.0
    }

    private fun inShop(candidate: SellCandidate, shopId: String): Boolean {
        val categories = lookup.shopCategories(shopId) ?: return false
        return candidate.categoryIds.any { it in categories }
    }

    companion object {
        private const val CATEGORY_PREFIX = "category:"

        val NONE = ItemFilter(emptyList(), emptyList(), emptyList())

        fun parseRule(raw: String): FilterRule? {
            if (raw.startsWith(CATEGORY_PREFIX)) {
                return raw.removePrefix(CATEGORY_PREFIX).takeIf { it.isNotEmpty() }?.let { CategoryRule(it) }
            }
            if (raw.isEmpty() || ':' in raw) return null
            return ShopItemRule(raw)
        }
    }
}
