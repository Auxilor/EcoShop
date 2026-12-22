package wiki.ecohub.ecoshop.sellchests.service

import wiki.ecohub.ecoshop.core.registry.ConfigDrivenRegistry
import wiki.ecohub.ecoshop.selling.integration.SellConfigParser
import org.bukkit.inventory.ItemStack

/** Every sell chest type, and the chests placed in loaded chunks. */
class SellChestService(
    private val registry: ConfigDrivenRegistry<SellChestType>,
    val items: SellChestItem,
    val index: SellChestIndex,
    val limits: SellChestLimits,
    val earnings: OfflineEarnings
) {
    fun all(): Collection<SellChestType> = registry.all()

    fun find(id: String?): SellChestType? = registry.find(id)

    /** Parses each type's `filters`, once every shop, category and item has loaded. */
    fun loadFilters(parser: SellConfigParser, warn: (String) -> Unit) {
        for (type in registry.all()) {
            type.filter = parser.filter(type.config.getSubsection("filters"), allowMultipliers = false) {
                warn("[sell chest ${type.id}] $it")
            }
        }
    }

    /** The sell chest type of [stack], or null if it isn't a sell chest of a loaded type. */
    fun typeOf(stack: ItemStack?): SellChestType? = registry.find(items.typeIdOf(stack))
}
