package wiki.ecohub.ecoshop.core.pricing

import kotlin.math.pow

/** Whole decay periods in [elapsedSeconds]; a non-positive [periodSeconds] decays once per check. */
fun elapsedDecayPeriods(elapsedSeconds: Long, periodSeconds: Long): Long =
    if (periodSeconds > 0) elapsedSeconds / periodSeconds else 1L

/** [counter] after [periods] compounded decay steps of [rate]. */
fun decayCounter(counter: Int, rate: Double, periods: Long): Int =
    (counter * (1.0 - rate).pow(periods.toDouble())).toInt()
