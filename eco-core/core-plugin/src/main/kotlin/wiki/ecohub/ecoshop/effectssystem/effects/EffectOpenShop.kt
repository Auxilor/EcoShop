package wiki.ecohub.ecoshop.effectssystem.effects

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.ecoshop.shops.service.ShopService
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

class EffectOpenShop(
    private val shops: ShopService
) : Effect<NoCompileData>("open_shop") {
    override val description = "Opens a shop for the player."

    override val categories = setOf("meta")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "shop",
            message = "You must specify the shop ID!",
            description = "The ID of the shop to open for the player.",
            type = ArgType.STRING
        )

        optional(
            "category",
            description = "The ID of a category to open directly, instead of the shop's main menu.",
            type = ArgType.STRING
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player
        val shop = shops.find(config.getString("shop"))
        val categoryId = config.getStringOrNull("category")
        val category = categoryId?.let { shops.categories.find(it) }

        return player != null && shop != null && (categoryId == null || category != null) &&
            shops.open(player, shop, category)
    }
}
