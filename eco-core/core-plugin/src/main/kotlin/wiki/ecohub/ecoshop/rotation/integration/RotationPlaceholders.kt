package wiki.ecohub.ecoshop.rotation.integration

import wiki.ecohub.ecoshop.core.placeholders.PlaceholderSource
import wiki.ecohub.ecoshop.rotation.service.RotationScheduler
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.ui.placeholder.Placeholder
import wiki.ecohub.ui.placeholder.type.DynamicPlaceholder
import java.util.regex.Pattern

private const val MILLIS_PER_SECOND = 1000L
private const val SECONDS_PER_HOUR = 3600L
private const val SECONDS_PER_MINUTE = 60L

private val ROTATION_PATTERN: Pattern = Pattern.compile("rotation_(.+)")

/**
 * `%ecoshop_rotation_<category>%`: the time until the category next rotates. eco strips the
 * `ecoshop_` prefix before matching, so the pattern sees e.g. `rotation_minerals`.
 */
class RotationPlaceholders(
    private val schedulerFor: (String) -> RotationScheduler?
) : PlaceholderSource {
    override fun externalPlaceholders(plugin: EcoPlugin): List<Placeholder> = listOf(
        DynamicPlaceholder(plugin, ROTATION_PATTERN) { args ->
            schedulerFor(args.removePrefix("rotation_"))
                ?.let { scheduler -> formatCountdown(plugin, scheduler.state.nextRotation) }
                .orEmpty()
        }
    )

    private fun formatCountdown(plugin: EcoPlugin, nextRotationMs: Long): String {
        val remaining = (nextRotationMs - System.currentTimeMillis()).coerceAtLeast(0L)
        if (remaining == 0L) {
            return plugin.langYml.getString("rotation-ready")
        }

        val totalSeconds = remaining / MILLIS_PER_SECOND
        val hours = totalSeconds / SECONDS_PER_HOUR
        val minutes = totalSeconds % SECONDS_PER_HOUR / SECONDS_PER_MINUTE
        val seconds = totalSeconds % SECONDS_PER_MINUTE

        return plugin.langYml.getString("rotation-countdown")
            .replace(oldValue = "%hours%", newValue = hours.toString())
            .replace(oldValue = "%minutes%", newValue = minutes.toString().padStart(2, '0'))
            .replace(oldValue = "%seconds%", newValue = seconds.toString().padStart(2, '0'))
    }
}
