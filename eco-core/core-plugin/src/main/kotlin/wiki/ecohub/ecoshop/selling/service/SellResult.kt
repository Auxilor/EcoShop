package wiki.ecohub.ecoshop.selling.service

import wiki.ecohub.ecoshop.selling.model.SellTotals

data class PaidLine(
    val candidate: SellCandidate,
    val units: Int,
    val multiplier: Double,
    val economyValue: Double?,
    val value: Double
)

/** What a commit actually did. */
data class SellResult(
    val paid: List<PaidLine>,
    val failed: List<QuoteLine>,
    val unsold: List<UnsoldSlot>
) {
    val soldUnits: Int
        get() = paid.sumOf { it.units }

    val economyTotal: Double
        get() = paid.sumOf { it.economyValue ?: 0.0 }

    fun totals(): SellTotals = paid.fold(SellTotals.EMPTY) { totals, line ->
        totals + saleTotals(line.candidate, line.units, line.value)
    }

    companion object {
        val EMPTY = SellResult(emptyList(), emptyList(), emptyList())
    }
}
