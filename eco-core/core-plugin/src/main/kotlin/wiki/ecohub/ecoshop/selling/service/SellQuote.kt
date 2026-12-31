package wiki.ecohub.ecoshop.selling.service

import wiki.ecohub.ecoshop.selling.model.SellTotals

data class SlotTake(val index: Int, val amount: Int)

/** One shop item's portion of a quote. [priceMultiplier] excludes the event multiplier. */
data class QuoteLine(
    val candidate: SellCandidate,
    val takes: List<SlotTake>,
    val units: Int,
    val baseValue: Double,
    val priceMultiplier: Double,
    val economyValue: Double?
)

enum class UnsoldReason {
    NOT_IN_SHOP,
    NOT_SELLABLE,
    FILTERED,
    NO_PERMISSION,
    MISSING_REQUIREMENTS,
    PLAYER_LIMIT,
    GLOBAL_LIMIT,
    CAP_REACHED,
    OFFLINE_INELIGIBLE
}

data class UnsoldSlot(val index: Int, val reason: UnsoldReason)

data class SellQuote(
    val request: SellRequest,
    val lines: List<QuoteLine>,
    val unsold: List<UnsoldSlot>
) {
    val isEmpty: Boolean
        get() = lines.isEmpty()

    /** Estimated totals. Excludes the event multiplier, which is only known at commit. */
    fun totals(): SellTotals = lines.fold(SellTotals.EMPTY) { totals, line ->
        totals + saleTotals(line.candidate, line.units, line.baseValue * line.priceMultiplier)
    }
}

internal fun saleTotals(candidate: SellCandidate, units: Int, value: Double): SellTotals {
    val type = candidate.sellPrice?.getIdentifier() ?: return SellTotals(units.toLong())
    return SellTotals(units.toLong(), mapOf(type to value))
}
