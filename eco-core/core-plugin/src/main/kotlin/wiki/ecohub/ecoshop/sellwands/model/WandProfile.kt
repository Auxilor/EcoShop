package wiki.ecohub.ecoshop.sellwands.model

import wiki.ecohub.ecoshop.selling.model.SellBypass
import wiki.ecohub.ecoshop.selling.service.ItemFilter
import wiki.ecohub.ecoshop.sellwands.service.SellWand
import wiki.ecohub.rules.condition.ConditionList

/** Cooldown and period limit of one wand type. */
data class WandLimits(
    val id: String,
    val cooldownSeconds: Int,
    val periodUses: Int,
    val periodMinutes: Int
)

/** The settings one wand use runs with: from a wand type, or inline effect args. */
data class WandProfile(
    val wand: SellWand?,
    val limits: WandLimits?,
    val multiplier: Double,
    val maxItems: Int,
    val maxValue: Double,
    val containers: ContainerTypes,
    val filter: ItemFilter,
    val bypass: SellBypass,
    val conditions: ConditionList?
) {
    companion object {
        fun from(wand: SellWand) = WandProfile(
            wand = wand,
            limits = wand.limits,
            multiplier = wand.multiplier,
            maxItems = wand.maxItemsPerUse,
            maxValue = wand.maxValuePerUse,
            containers = wand.containers,
            filter = wand.filter,
            bypass = wand.bypass,
            conditions = wand.conditions
        )
    }
}
