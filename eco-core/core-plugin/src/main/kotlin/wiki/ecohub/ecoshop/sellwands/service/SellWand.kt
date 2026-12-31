package wiki.ecohub.ecoshop.sellwands.service

import wiki.ecohub.ecoshop.api.wand.SellWand as ApiSellWand
import wiki.ecohub.ecoshop.selling.model.SellBypass
import wiki.ecohub.ecoshop.selling.service.ItemFilter
import wiki.ecohub.ecoshop.sellwands.model.ContainerTypes
import wiki.ecohub.ecoshop.sellwands.model.InspectDisplay
import wiki.ecohub.ecoshop.sellwands.model.WandInspectConfig
import wiki.ecohub.ecoshop.sellwands.model.WandLimits
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.game.item.Items
import wiki.ecohub.rules.condition.Conditions

private const val DEFAULT_PERIOD_MINUTES = 1440
private const val DEFAULT_INSPECT_TICKS = 60
private const val DEFAULT_INSPECT_HEIGHT = 1.5

/** A wand type from `sellwands/<id>.yml`. */
class SellWand(
    override val id: String,
    val config: Config,
    val bypass: SellBypass,
    context: ViolationContext
) : ApiSellWand {
    val baseItem = Items.lookup(config.getString("item")).getItem()

    override val displayName: String = config.getFormattedStringOrNull("name") ?: id

    val loreTemplate: List<String> = config.getFormattedStrings("lore")

    override val maxUses = config.getIntOrNull("uses") ?: -1

    val limits = WandLimits(
        id = id,
        cooldownSeconds = config.getIntOrNull("cooldown") ?: 0,
        periodUses = config.getIntOrNull("period-limit.uses") ?: -1,
        periodMinutes = config.getIntOrNull("period-limit.period") ?: DEFAULT_PERIOD_MINUTES
    )

    val maxItemsPerUse = (config.getIntOrNull("max-items-per-use") ?: -1).let { if (it < 0) Int.MAX_VALUE else it }

    val maxValuePerUse = (config.getDoubleOrNull("max-value-per-use") ?: -1.0)
        .let { if (it < 0) Double.MAX_VALUE else it }

    override val multiplier = config.getDoubleOrNull("multiplier") ?: 1.0

    val requireSneak = config.getBoolOrNull("require-sneak") == true

    val breakWhenEmpty = config.getBoolOrNull("break-when-empty") != false

    val containers = ContainerTypes(config.getStrings("containers"))

    /** Set once shops are loaded; wands load before shops so shop items can look them up. */
    @Volatile
    var filter: ItemFilter = ItemFilter.NONE

    val conditions = Conditions.compile(config.getSubsections("conditions"), context.with("conditions"))

    val inspect = config.getSubsection("inspect").let { inspect ->
        WandInspectConfig(
            enabled = inspect.getBoolOrNull("enabled") != false,
            display = InspectDisplay.entries
                .firstOrNull { it.name.equals(inspect.getStringOrNull("display"), ignoreCase = true) }
                ?: InspectDisplay.MESSAGE,
            durationTicks = (inspect.getIntOrNull("duration") ?: DEFAULT_INSPECT_TICKS).coerceAtLeast(1),
            height = inspect.getDoubleOrNull("height") ?: DEFAULT_INSPECT_HEIGHT,
            lines = inspect.getStrings("lines")
        )
    }
}
