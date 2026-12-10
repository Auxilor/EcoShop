package com.willfp.ecoshop.sellchests.integration

import com.willfp.ecoshop.core.error.LoadContext
import com.willfp.ecoshop.core.persistence.ShopKeys
import com.willfp.ecoshop.core.registry.ConfigLoader
import com.willfp.ecoshop.sellchests.service.SellChestItem
import com.willfp.ecoshop.sellchests.service.SellChestType
import com.willfp.ecoshop.selling.integration.SellConfigParser
import wiki.ecohub.config.Config
import wiki.ecohub.game.item.CustomItem
import wiki.ecohub.game.item.Items
import java.util.concurrent.ConcurrentHashMap

/** Loads a sell chest type and registers it as `ecoshop:sellchest_<id>` in eco item lookups. */
class SellChestTypeLoader(
    private val parser: SellConfigParser,
    private val chestItem: SellChestItem
) : ConfigLoader<SellChestType> {
    private val registered = ConcurrentHashMap.newKeySet<String>()

    override fun load(id: String, config: Config, context: LoadContext): SellChestType {
        val type = SellChestType(id, config, parser.bypass(config.getSubsection("bypass")), context)

        CustomItem(
            ShopKeys.customItem("sellchest_$id"),
            { stack -> chestItem.typeIdOf(stack) == id },
            chestItem.create(type)
        ).register()
        registered += id
        return type
    }

    /** Drops the lookup ids of every type, so types removed from config stop resolving. */
    fun unregisterAll() {
        registered.forEach { Items.removeCustom(ShopKeys.customItem("sellchest_$it")) }
        registered.clear()
    }
}
