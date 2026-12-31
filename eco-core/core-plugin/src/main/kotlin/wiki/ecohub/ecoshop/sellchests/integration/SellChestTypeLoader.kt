package wiki.ecohub.ecoshop.sellchests.integration

import wiki.ecohub.ecoshop.core.error.LoadContext
import wiki.ecohub.ecoshop.core.persistence.ShopKeys
import wiki.ecohub.ecoshop.core.registry.ConfigLoader
import wiki.ecohub.ecoshop.sellchests.service.SellChestItem
import wiki.ecohub.ecoshop.sellchests.service.SellChestType
import wiki.ecohub.ecoshop.selling.integration.SellConfigParser
import wiki.ecohub.config.Config
import wiki.ecohub.game.item.CustomItem
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.lookup.LookupKey
import java.util.concurrent.ConcurrentHashMap

/** Loads a sell chest type and registers it as `ecoshop:sellchest_<id>` in eco item lookups. */
class SellChestTypeLoader(
    private val parser: SellConfigParser,
    private val chestItem: SellChestItem
) : ConfigLoader<SellChestType> {
    private val registered = ConcurrentHashMap.newKeySet<String>()

    override fun load(id: String, config: Config, context: LoadContext): SellChestType {
        val type = SellChestType(id, config, parser.bypass(config.getSubsection("bypass")), context)

        @LookupKey("ecoshop:sellchest_<id>")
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
