package wiki.ecohub.ecoshop.items.integration

import org.bukkit.Bukkit
import org.bukkit.permissions.Permission
import org.bukkit.permissions.PermissionDefault
import org.bukkit.plugin.PluginManager
import org.bukkit.plugin.SimplePluginManager
import wiki.ecohub.core.platform.Platform
import wiki.ecohub.core.platform.registerPermission

/** Registers `ecoshop.buy.<id>` and `ecoshop.sell.<id>` under their wildcards. */
object ShopItemPermissions {
    /**
     * Registers the permissions of [itemIds] together. Every other way to add them recalculates the
     * permissions of all players once per item.
     */
    fun register(itemIds: Collection<String>) {
        registerChildren(
            prefix = "ecoshop.buy",
            itemIds = itemIds,
            description = "Allows buying",
            wildcardDescription = "Allows buying all items from shops"
        )
        registerChildren(
            prefix = "ecoshop.sell",
            itemIds = itemIds,
            description = "Allows selling",
            wildcardDescription = "Allows selling all items to shops"
        )
    }

    private fun registerChildren(
        prefix: String,
        itemIds: Collection<String>,
        description: String,
        wildcardDescription: String
    ) {
        val pluginManager = Bukkit.getPluginManager()
        val permissions = itemIds.asSequence()
            .distinctBy { it.lowercase() }
            .filter { pluginManager.getPermission("$prefix.$it") == null }
            .map { Permission("$prefix.$it", "$description $it", PermissionDefault.TRUE) }
            .toList()

        if (permissions.isEmpty()) {
            return
        }

        val wildcard = pluginManager.getPermission("$prefix.*")
            ?: Permission("$prefix.*", wildcardDescription, PermissionDefault.TRUE).also {
                pluginManager.registerPermission(it)
            }

        wildcard.children += permissions.associate { it.name to true }
        pluginManager.registerTogether(permissions)
    }

    @Suppress("DEPRECATION")
    private fun PluginManager.registerTogether(permissions: List<Permission>) {
        if (Platform.current.isPaper) {
            addPermissions(permissions)
        } else if (this is SimplePluginManager) {
            permissions.forEach { addPermission(it, false) }
            dirtyPermissibles()
        }
    }
}
