package wiki.ecohub.ecoshop.sellwands.integration

import wiki.ecohub.ecoshop.core.error.LoadContext
import wiki.ecohub.ecoshop.core.persistence.ShopKeys
import wiki.ecohub.ecoshop.core.registry.ConfigLoader
import wiki.ecohub.ecoshop.selling.integration.SellConfigParser
import wiki.ecohub.ecoshop.sellwands.service.SellWand
import wiki.ecohub.ecoshop.sellwands.service.WandItem
import wiki.ecohub.config.Config
import wiki.ecohub.game.item.CustomItem
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.lookup.LookupKey
import java.util.concurrent.ConcurrentHashMap

/** Loads a wand type and registers it as `ecoshop:sellwand_<id>` in eco item lookups. */
class SellWandLoader(
    private val parser: SellConfigParser,
    private val wandItem: WandItem
) : ConfigLoader<SellWand> {
    private val registered = ConcurrentHashMap.newKeySet<String>()

    override fun load(id: String, config: Config, context: LoadContext): SellWand? {
        val item = config.getString("item")
        if (Items.lookup(item).getItem().itemMeta == null) {
            context.violation(param = "item", message = "[sell wand $id] Invalid item '$item'")
            return null
        }

        val wand = SellWand(id, config, parser.bypass(config.getSubsection("bypass")), context.violationContext)

        @LookupKey("ecoshop:sellwand_<id>")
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
