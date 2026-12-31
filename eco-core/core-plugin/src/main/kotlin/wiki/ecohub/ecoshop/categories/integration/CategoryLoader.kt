package wiki.ecohub.ecoshop.categories.integration

import wiki.ecohub.ecoshop.categories.model.CategoryLayout
import wiki.ecohub.ecoshop.categories.service.ShopCategory
import wiki.ecohub.ecoshop.core.error.LoadContext
import wiki.ecohub.ecoshop.core.registry.ConfigLoader
import wiki.ecohub.ecoshop.items.integration.ShopItemFactory
import wiki.ecohub.ecoshop.items.integration.parseCategoryDynamicPricing
import wiki.ecohub.ecoshop.items.service.ShopItemService
import wiki.ecohub.ecoshop.rotation.service.RotationScheduler
import wiki.ecohub.config.Config
import wiki.ecohub.core.plugin.EcoPlugin

/** Loads a category and registers its items. */
class CategoryLoader(
    private val plugin: EcoPlugin,
    private val factory: ShopItemFactory,
    private val items: ShopItemService,
    private val onRotate: (ShopCategory) -> Unit
) : ConfigLoader<ShopCategory> {
    override fun load(id: String, config: Config, context: LoadContext): ShopCategory {
        val pricing = if (config.has("dynamic-pricing")) {
            parseCategoryDynamicPricing(config.getSubsection("dynamic-pricing"))
        } else {
            null
        }

        val categoryItems = config.getSubsections("items").mapNotNull { itemConfig ->
            factory.create(itemConfig, pricing, context)?.also { item ->
                item.addCategory(id)
                items.register(item)
            }
        }

        val rotationEnabled = config.getBoolOrNull("rotation.enabled") == true
        val masks = config.getSubsections("gui.pages").map { it.getInt("page") to it.getStrings("mask.pattern") }
        val layout = CategoryLayout.from(id, masks, categoryItems, rotationEnabled) {
            context.violation(param = "rotation", message = it)
        }

        var category: ShopCategory? = null
        val scheduler = layout.plan?.let { plan ->
            RotationScheduler(plugin, id, config.getSubsection("rotation"), plan) {
                val rotated = category
                if (rotated != null) {
                    onRotate(rotated)
                }
            }
        }

        return ShopCategory(id, config, categoryItems, layout, scheduler).also { category = it }
    }
}
