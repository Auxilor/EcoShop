package wiki.ecohub.ecoshop.items.integration

import org.bukkit.Bukkit
import org.bukkit.permissions.Permission
import org.bukkit.permissions.PermissionDefault
import wiki.ecohub.core.platform.registerPermission

/** Registers `ecoshop.buy.<id>` and `ecoshop.sell.<id>` under their wildcards. */
object ShopItemPermissions {
    fun register(itemId: String) {
        registerChild(
            prefix = "ecoshop.buy",
            itemId = itemId,
            description = "Allows buying $itemId",
            wildcardDescription = "Allows buying all items from shops"
        )
        registerChild(
            prefix = "ecoshop.sell",
            itemId = itemId,
            description = "Allows selling $itemId",
            wildcardDescription = "Allows selling all items to shops"
        )
    }

    private fun registerChild(prefix: String, itemId: String, description: String, wildcardDescription: String) {
        val pluginManager = Bukkit.getPluginManager()
        if (pluginManager.getPermission("$prefix.$itemId") != null) {
            return
        }

        val wildcard = pluginManager.getPermission("$prefix.*")
            ?: Permission("$prefix.*", wildcardDescription, PermissionDefault.TRUE).also {
                pluginManager.registerPermission(it)
            }

        val permission = Permission("$prefix.$itemId", description, PermissionDefault.TRUE)
        pluginManager.registerPermission(permission, wildcard)
    }
}
