package wiki.ecohub.ecoshop.rotation.service

import wiki.ecohub.ecoshop.items.service.ShopItem
import wiki.ecohub.ecoshop.rotation.model.CategoryRotationState
import wiki.ecohub.ecoshop.rotation.model.RotationPlan
import org.bukkit.Bukkit
import wiki.ecohub.config.Config
import wiki.ecohub.core.platform.runGlobal
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.scheduler.EcoTask
import wiki.ecohub.math.NumberUtils
import java.io.File
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.concurrent.TimeUnit

/** Draws a category's rotating items into its `r` slots and redraws them on schedule. */
class RotationScheduler(
    private val plugin: EcoPlugin,
    private val categoryId: String,
    private val rotationConfig: Config,
    plan: RotationPlan,
    private val onRotate: (CategoryRotationState) -> Unit
) {
    private val rotatingItems = plan.rotatingItems

    private val fixedSlotItems = plan.fixedSlotItems

    private val capacity = plan.capacity

    private val stateDir = File(plugin.dataFolder, "rotation")

    @Volatile
    var state: CategoryRotationState = CategoryRotationState(categoryId, emptyList(), 0L)
        private set

    @Volatile
    private var task: EcoTask? = null

    fun start() {
        state = CategoryRotationState.load(categoryId, stateDir)
        val now = System.currentTimeMillis()
        if (state.nextRotation <= now) {
            rotate()
        } else {
            val delayTicks = ((state.nextRotation - now) / 50).coerceAtLeast(1L)
            scheduleRotation(delayTicks)
        }
    }

    fun forceRotate() {
        Bukkit.getServer().runGlobal(plugin) {
            task?.cancel()
            rotate()
        }
    }

    fun persist() {
        state.save(stateDir)
    }

    fun stop() {
        task?.cancel()
        task = null
    }

    private fun rotate() {
        val nextMs = computeNextRotationMs()
        val newActiveItems = resolveSlotsFixedFirst()

        state = CategoryRotationState(categoryId, newActiveItems, nextMs)
        persist()

        if (rotationConfig.getBool("reset-limits")) {
            resetOnlinePlayerLimits()
        }

        onRotate(state)

        val delayTicks = ((nextMs - System.currentTimeMillis()) / 50).coerceAtLeast(20L)
        scheduleRotation(delayTicks)
    }

    private fun scheduleRotation(delayTicks: Long) {
        task = plugin.scheduler.global().runLater(delayTicks) { rotate() }
    }

    private fun computeNextRotationMs(): Long {
        return when {
            rotationConfig.has("rotation-time.interval") -> {
                System.currentTimeMillis() + parseIntervalMs(rotationConfig.getString("rotation-time.interval"))
            }

            rotationConfig.has("rotation-time.server-time") -> {
                computeNextServerTimeMs(rotationConfig.getString("rotation-time.server-time"))
            }

            else -> {
                plugin.logger.warning(
                    "Rotation: category '$categoryId' has no rotation-time.interval or " +
                        "rotation-time.server-time; defaulting to 1h."
                )
                System.currentTimeMillis() + TimeUnit.HOURS.toMillis(1)
            }
        }
    }

    private fun computeNextServerTimeMs(timeStr: String): Long {
        val target = LocalTime.parse(timeStr, DateTimeFormatter.ofPattern("HH:mm"))
        val zone = ZoneId.systemDefault()
        val now = LocalDateTime.now(zone)
        var next = LocalDateTime.of(LocalDate.now(zone), target)
        if (!next.isAfter(now)) next = next.plusDays(1)
        return next.atZone(zone).toInstant().toEpochMilli()
    }

    private fun resolveSlotsFixedFirst(): List<String> {
        if (capacity <= 0) return emptyList()
        val result = Array(capacity) { "" }
        val available = (0 until capacity).toMutableList()
        val fixedIds = fixedSlotItems.values.map { it.id }.toSet()

        for ((idx, item) in fixedSlotItems) {
            if (idx >= capacity) continue
            result[idx] = item.id
            available.remove(idx)
        }

        val alwaysShow = rotatingItems.filter { it.alwaysShow && it.id !in fixedIds }
        for (item in weightedDistinctSample(alwaysShow, available.size)) {
            result[available.removeFirst()] = item.id
        }

        val placed = result.filter { it.isNotEmpty() }.toSet()
        val pool = rotatingItems.filter { !it.alwaysShow && it.id !in placed && it.id !in fixedIds }
        for (item in weightedDistinctSample(pool, available.size)) {
            result[available.removeFirst()] = item.id
        }

        return result.toList()
    }

    private fun weightedDistinctSample(items: List<ShopItem>, count: Int): List<ShopItem> {
        if (count <= 0 || items.isEmpty()) return emptyList()
        return items.asSequence()
            .map { item ->
                val roll = NumberUtils.randFloat(min = 0.0, max = 1.0)
                item to Math.pow(roll, 1.0 / item.rotationWeight.coerceAtLeast(1))
            }
            .sortedByDescending { it.second }
            .take(count)
            .map { it.first }
            .toList()
    }

    private fun resetOnlinePlayerLimits() {
        for (player in Bukkit.getOnlinePlayers()) {
            for (item in rotatingItems) {
                item.bought.resetPlayer(player)
                item.sold.resetPlayer(player)
            }
        }
    }
}

private fun parseIntervalMs(interval: String): Long {
    val value = interval.dropLast(1).toLongOrNull()
        ?: throw IllegalArgumentException("Invalid interval value: $interval")
    return when (interval.last()) {
        's' -> TimeUnit.SECONDS.toMillis(value)
        'm' -> TimeUnit.MINUTES.toMillis(value)
        'h' -> TimeUnit.HOURS.toMillis(value)
        'd' -> TimeUnit.DAYS.toMillis(value)
        else -> throw IllegalArgumentException("Unknown interval unit in: $interval")
    }
}
