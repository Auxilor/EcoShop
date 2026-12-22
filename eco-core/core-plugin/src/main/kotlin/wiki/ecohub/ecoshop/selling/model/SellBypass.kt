package wiki.ecohub.ecoshop.selling.model

/**
 * Checks a sell skips. A bypassed check is skipped entirely: the sale ignores it
 * and does not write the matching counter.
 */
data class SellBypass(
    val dynamicPricing: Boolean = false,
    val playerLimits: Boolean = false,
    val globalLimits: Boolean = false
) {
    companion object {
        val NONE = SellBypass()
    }
}
