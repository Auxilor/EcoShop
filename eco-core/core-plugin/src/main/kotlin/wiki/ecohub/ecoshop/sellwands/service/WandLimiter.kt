package wiki.ecohub.ecoshop.sellwands.service

import wiki.ecohub.ecoshop.sellwands.model.WandLimits
import org.bukkit.OfflinePlayer
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

data class PeriodState(val uses: Int, val startSeconds: Int)

interface PeriodStore {
    fun read(player: OfflinePlayer, wandId: String): PeriodState

    fun write(player: OfflinePlayer, wandId: String, state: PeriodState)
}

sealed interface LimitCheck {
    object Allowed : LimitCheck

    data class OnCooldown(val remainingMillis: Long) : LimitCheck

    data class PeriodExhausted(val resetsInSeconds: Int) : LimitCheck
}

private const val MILLIS_PER_SECOND = 1000L
private const val SECONDS_PER_MINUTE = 60

/** Cooldowns (in memory) and period limits (persistent) per player per wand type. */
class WandLimiter(
    private val store: PeriodStore,
    private val clock: () -> Long = System::currentTimeMillis
) {
    private val lastUse = ConcurrentHashMap<UUID, ConcurrentHashMap<String, Long>>()

    fun check(player: OfflinePlayer, limits: WandLimits): LimitCheck {
        val now = clock()

        val last = lastUse[player.uniqueId]?.get(limits.id)
        val cooldownMillis = limits.cooldownSeconds * MILLIS_PER_SECOND
        val state = if (limits.periodUses >= 0) currentPeriod(player, limits, now) else null

        return when {
            limits.cooldownSeconds > 0 && last != null && now - last < cooldownMillis -> {
                LimitCheck.OnCooldown(cooldownMillis - (now - last))
            }

            state != null && state.uses >= limits.periodUses -> {
                val nowSeconds = (now / MILLIS_PER_SECOND).toInt()
                LimitCheck.PeriodExhausted(state.startSeconds + limits.periodMinutes * SECONDS_PER_MINUTE - nowSeconds)
            }

            else -> {
                LimitCheck.Allowed
            }
        }
    }

    fun recordUse(player: OfflinePlayer, limits: WandLimits) {
        val now = clock()
        lastUse.computeIfAbsent(player.uniqueId) { ConcurrentHashMap() }[limits.id] = now

        if (limits.periodUses >= 0) {
            val state = currentPeriod(player, limits, now)
            val nowSeconds = (now / MILLIS_PER_SECOND).toInt()
            val start = if (state.uses == 0) nowSeconds else state.startSeconds
            store.write(player, limits.id, PeriodState(uses = state.uses + 1, startSeconds = start))
        }
    }

    fun periodUses(player: OfflinePlayer, limits: WandLimits): Int =
        currentPeriod(player, limits, clock()).uses

    private fun currentPeriod(player: OfflinePlayer, limits: WandLimits, now: Long): PeriodState {
        val state = store.read(player, limits.id)
        val nowSeconds = (now / MILLIS_PER_SECOND).toInt()
        val expired = state.startSeconds == 0 ||
            nowSeconds - state.startSeconds >= limits.periodMinutes * SECONDS_PER_MINUTE

        return if (expired) PeriodState(0, 0) else state
    }
}
