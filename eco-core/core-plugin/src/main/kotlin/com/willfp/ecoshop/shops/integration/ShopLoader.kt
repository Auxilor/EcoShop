package com.willfp.ecoshop.shops.integration

import com.willfp.ecoshop.core.error.LoadContext
import com.willfp.ecoshop.core.registry.ConfigLoader
import com.willfp.ecoshop.shops.service.Shop
import wiki.ecohub.config.Config
import wiki.ecohub.core.plugin.EcoPlugin

/** Loads a shop. Its command is registered once every shop has loaded. */
class ShopLoader(
    private val plugin: EcoPlugin
) : ConfigLoader<Shop> {
    override fun load(id: String, config: Config, context: LoadContext): Shop = Shop(id, config, plugin)
}
