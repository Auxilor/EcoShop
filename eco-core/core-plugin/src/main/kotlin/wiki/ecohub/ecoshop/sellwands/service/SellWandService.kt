package wiki.ecohub.ecoshop.sellwands.service

import wiki.ecohub.ecoshop.core.registry.ConfigDrivenRegistry
import wiki.ecohub.ecoshop.selling.integration.SellConfigParser
import wiki.ecohub.ecoshop.sellwands.integration.ContainerAccess
import org.bukkit.inventory.ItemStack

/** Every wand type, and what selling with one needs. */
class SellWandService(
    private val registry: ConfigDrivenRegistry<SellWand>,
    val items: WandItem,
    val seller: WandSeller,
    val access: ContainerAccess
) {
    fun all(): Collection<SellWand> = registry.all()

    fun find(id: String?): SellWand? = registry.find(id)

    /** Parses each wand's `filters`, once every shop, category and item has loaded. */
    fun loadFilters(parser: SellConfigParser, warn: (String) -> Unit) {
        for (wand in registry.all()) {
            wand.filter = parser.filter(wand.config.getSubsection("filters"), allowMultipliers = true) {
                warn("[sell wand ${wand.id}] $it")
            }
        }
    }

    /** The wand type of [stack], or null if it isn't a wand of a loaded type. */
    fun wandOf(stack: ItemStack?): SellWand? = items.idOf(stack)?.let { registry.find(it) }
}
