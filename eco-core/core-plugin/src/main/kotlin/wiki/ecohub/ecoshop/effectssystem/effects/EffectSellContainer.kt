package wiki.ecohub.ecoshop.effectssystem.effects

import org.bukkit.Material
import org.bukkit.block.Container
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.config.section.getIntFromExpression
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.ecoshop.core.world.liveState
import wiki.ecohub.ecoshop.selling.integration.SellConfigParser
import wiki.ecohub.ecoshop.sellwands.model.ContainerTypes
import wiki.ecohub.ecoshop.sellwands.model.WandProfile
import wiki.ecohub.ecoshop.sellwands.service.SellWandService
import wiki.ecohub.game.world.isReachable
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

class EffectSellContainer(
    private val plugin: EcoPlugin,
    private val wands: SellWandService,
    private val parser: SellConfigParser
) : Effect<NoCompileData>("sell_container") {
    override val description = "Sells the sellable contents of the container at the trigger location, like a sell wand."

    override val categories = setOf("economy")

    override val additionalInfo = listOf(
        "Per-item wand uses don't apply; use the effect's own cooldown and limit arguments instead.",
        "If wand is set, the wand's settings, conditions, cooldown and period limit apply; other arguments are ignored."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.LOCATION
    )

    override val arguments = arguments {
        optional(
            "wand",
            description =
                "The ID of a sell wand to copy filters, multiplier, caps, containers, cooldown and period limit from.",
            type = ArgType.STRING,
            example = "golden"
        )
        optional(
            "multiplier",
            description = "The sell price multiplier. Supports expressions.",
            type = ArgType.EXPRESSION,
            default = "1",
            example = "1 + %level% * 0.1"
        )
        optional(
            "containers",
            description = "The container blocks this works on. shulker_box matches every colour.",
            type = ArgType.STRING_LIST,
            default = "[chest, trapped_chest, barrel]",
            example = listOf("chest", "barrel", "shulker_box"),
            enumClass = Material::class
        )
        inherit("filters") { SellFilterArguments }
        describeInherit(
            subsection = "filters",
            description = "Which items to sell: shops, whitelist, blacklist, and extra multipliers for matching items."
        )
        optional(
            "max-items",
            description = "The max items sold per use, or -1 for no limit. Supports expressions.",
            type = ArgType.EXPRESSION,
            default = "-1",
            example = "1728"
        )
        optional(
            "max-value",
            description =
                "Max money earned per use, or -1 for no limit. Only counts eco:economy prices. Supports expressions.",
            type = ArgType.EXPRESSION,
            default = "-1",
            example = "50000"
        )
        inherit("bypass") { SellBypassArguments }
        describeInherit(
            subsection = "bypass",
            description =
                "Checks to skip: dynamic-pricing, player-limits, global-limits. Skipped ones are not applied or counted."
        )
    }

    /** The access check fires a click of its own, which must not sell again. */
    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player?.takeUnless { wands.access.isFiringSynthetic }
        val container = data.location?.takeIf { it.isReachable() }?.run { block.liveState } as? Container
        val profile = profileFor(config, data)?.takeIf { container != null && it.containers.matches(container.type) }

        return if (player == null || container == null || profile == null) {
            false
        } else if (!wands.access.canAccess(player, container.block)) {
            player.sendMessage(plugin.langYml.getMessage("sellwand.no-access"))
            false
        } else {
            wands.seller.use(player, container.block, container, profile, consumeFromHand = false)
        }
    }

    private fun profileFor(config: Config, data: TriggerData): WandProfile? {
        val wandId = config.getStringOrNull("wand")

        return if (wandId != null) {
            wands.find(wandId)?.let { WandProfile.from(it) }
        } else {
            inlineProfile(config, data)
        }
    }

    private fun inlineProfile(config: Config, data: TriggerData): WandProfile {
        val containerNames = config.getStrings("containers").ifEmpty { listOf("chest", "trapped_chest", "barrel") }
        val maxItems = if (config.has("max-items")) config.getIntFromExpression("max-items", data) else -1
        val maxValue = if (config.has("max-value")) config.getDoubleFromExpression("max-value", data) else -1.0

        return WandProfile(
            wand = null,
            limits = null,
            multiplier = if (config.has("multiplier")) config.getDoubleFromExpression("multiplier", data) else 1.0,
            maxItems = if (maxItems < 0) Int.MAX_VALUE else maxItems,
            maxValue = if (maxValue < 0) Double.MAX_VALUE else maxValue,
            containers = ContainerTypes(containerNames),
            filter = parser.filter(config.getSubsection("filters"), allowMultipliers = true) {
                plugin.logger.warning("[sell_container effect] $it")
            },
            bypass = parser.bypass(config.getSubsection("bypass")),
            conditions = null
        )
    }
}
