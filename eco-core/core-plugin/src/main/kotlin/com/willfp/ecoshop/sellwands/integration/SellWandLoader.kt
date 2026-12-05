package com.willfp.ecoshop.sellwands.integration

import com.willfp.ecoshop.core.error.LoadContext
import com.willfp.ecoshop.core.persistence.ShopKeys
import com.willfp.ecoshop.core.registry.ConfigLoader
import com.willfp.ecoshop.selling.integration.SellConfigParser
import com.willfp.ecoshop.sellwands.service.SellWand
import com.willfp.ecoshop.sellwands.service.WandItem
import wiki.ecohub.config.Config
import wiki.ecohub.game.item.CustomItem
import wiki.ecohub.game.item.Items
import java.util.concurrent.ConcurrentHashMap

/** Loads a wand type and registers it as `ecoshop:sellwand_<id>` in eco item lookups. */
class SellWandLoader(
    private val parser: SellConfigParser,
    private val wandItem: WandItem
) : ConfigLoader<SellWand> {
    private val registered = ConcurrentHashMap.newKeySet<String>()

    override fun load(id: String, config: Config, context: LoadContext): SellWand {
        val wand = SellWand(id, config, parser.bypass(config.getSubsection("bypass")), context.violationContext)

        CustomItem(
            ShopKeys.customItem("sellwand_$id"),
            { stack -> wandItem.idOf(stack) == id },
            wandItem.create(wand)
        ).register()
        registered += id
        return wand
    }

    /** Drops the lookup ids of every wand, so types removed from config stop resolving. */
    fun unregisterAll() {
        registered.forEach { Items.removeCustom(ShopKeys.customItem("sellwand_$it")) }
        registered.clear()
    }
}
