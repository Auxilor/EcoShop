package wiki.ecohub.ecoshop.sellwands.model

enum class InspectDisplay { MESSAGE, HOLOGRAM, BOTH }

/** Left-click preview settings for a wand type. */
data class WandInspectConfig(
    val enabled: Boolean,
    val display: InspectDisplay,
    val durationTicks: Int,
    val height: Double,
    val lines: List<String>
)
