package wiki.ecohub.ecoshop.selling.service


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
    fun allows(candidate: SellCandidate): Boolean {
        val inAllowedShop = shops.isEmpty() || shops.any { inShop(candidate, it) }
        val whitelisted = whitelist.isEmpty() || whitelist.any { it.matches(candidate) }

        return inAllowedShop && blacklist.none { it.matches(candidate) } && whitelisted
    }

    fun multiplierFor(candidate: SellCandidate): Double {
        return multipliers
            .filter { it.rule.matches(candidate) }
            .maxByOrNull { it.rule.specificity }
            ?.multiplier
            ?: 1.0
    }

    private fun inShop(candidate: SellCandidate, shopId: String): Boolean {
        val categories = lookup.shopCategories(shopId) ?: return false
        return candidate.categoryIds.any { it in categories }
    }

    companion object {
        private const val CATEGORY_PREFIX = "category:"

        val NONE = ItemFilter(emptyList(), emptyList(), emptyList())

        fun parseRule(raw: String): FilterRule? = when {
            raw.startsWith(CATEGORY_PREFIX) -> {
                raw.removePrefix(CATEGORY_PREFIX).takeIf { it.isNotEmpty() }?.let { CategoryRule(it) }
            }

            raw.isEmpty() || ':' in raw -> {
                null
            }

            else -> {
                ShopItemRule(raw)
            }
        }
    }
}
