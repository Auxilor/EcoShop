package wiki.ecohub.ecoshop.shops.integration

import wiki.ecohub.ecoshop.core.error.LoadContext
import wiki.ecohub.ecoshop.core.registry.ConfigLoader
import wiki.ecohub.ecoshop.shops.service.Shop
import wiki.ecohub.config.Config
import wiki.ecohub.core.plugin.EcoPlugin

/** Loads a shop. Its command is registered once every shop has loaded. */
class ShopLoader(
    private val plugin: EcoPlugin
) : ConfigLoader<Shop> {
    override fun load(id: String, config: Config, context: LoadContext): Shop = Shop(id, config, plugin)
}
