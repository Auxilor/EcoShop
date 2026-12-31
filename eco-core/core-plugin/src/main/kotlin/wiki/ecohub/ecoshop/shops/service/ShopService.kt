package wiki.ecohub.ecoshop.shops.service

import wiki.ecohub.ecoshop.categories.service.ShopCategory
import wiki.ecohub.ecoshop.categories.ui.CategoryMenus
import wiki.ecohub.ecoshop.core.registry.ConfigDrivenRegistry
import wiki.ecohub.ecoshop.shops.ui.ShopMenus
import org.bukkit.entity.Player
import wiki.ecohub.core.command.EcoCommand
import java.util.concurrent.ConcurrentHashMap

/** Every shop and category, and how to open them. */
class ShopService(
    private val shops: ConfigDrivenRegistry<Shop>,
    /** Every loaded category. */
    val categories: ConfigDrivenRegistry<ShopCategory>,
    private val shopMenus: ShopMenus,
    private val categoryMenus: CategoryMenus
) {
    private val commands = ConcurrentHashMap<String, EcoCommand>()

    fun all(): Collection<Shop> = shops.all()

    fun find(id: String?): Shop? = shops.find(id)

    /**
     * Opens [shop] for [player]: its menu, or [category] or the shop's direct category in its place.
     * Returns false if there is nothing to open.
     */
    fun open(player: Player, shop: Shop, category: ShopCategory? = null): Boolean {
        val menu = if (category == null) shopMenus.menu(shop) else null
        val direct = category ?: if (menu == null) categories.find(shop.directCategoryId) else null

        when {
            direct != null -> categoryMenus.openDirect(player, direct, shop)
            menu != null -> menu.open(player)
        }

        return direct != null || menu != null
    }

    /** Registers the command of every shop, made by [commandFor]. */
    fun registerCommands(commandFor: (Shop) -> EcoCommand) {
        for (shop in all()) {
            val command = commandFor(shop)
            command.register()
            commands[shop.id] = command
        }
    }

    fun unregisterCommands() {
        commands.values.forEach { it.unregister() }
        commands.clear()
    }
}
