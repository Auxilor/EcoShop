package wiki.ecohub.ecoshop.selling.service

/** Shop lookups for [ItemFilter], implemented over the shop slice and replaced in tests. */
interface FilterLookup {
    /** Category ids placed in the shop, or null if the shop doesn't exist. */
    fun shopCategories(shopId: String): Set<String>?

    fun categoryExists(id: String): Boolean

    fun shopItemExists(id: String): Boolean

    /** Knows no shops, categories or items; enough for a filter with no rules. */
    object None : FilterLookup {
        override fun shopCategories(shopId: String): Set<String>? = null

        override fun categoryExists(id: String) = false

        override fun shopItemExists(id: String) = false
    }
}
