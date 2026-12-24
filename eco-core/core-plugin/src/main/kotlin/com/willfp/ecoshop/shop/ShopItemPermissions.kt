package com.willfp.ecoshop.shop

import com.willfp.eco.core.Prerequisite
import org.bukkit.Bukkit
import org.bukkit.permissions.Permission
import org.bukkit.permissions.PermissionDefault
import org.bukkit.plugin.SimplePluginManager

/**
 * Register the buy and sell permissions of [itemIds] with one recalculation of player permissions.
 *
 * [Permission.addParent] and, on Paper, every [SimplePluginManager.addPermission] overload recalculate every player
 * on each call, so neither is used there.
 */
internal fun registerItemPermissions(itemIds: Collection<String>) {
    val permissions = createMissingPermissions(
        itemIds = itemIds,
        node = "ecoshop.buy",
        description = "Allows buying",
        wildcardDescription = "Allows buying all items from shops"
    ) + createMissingPermissions(
        itemIds = itemIds,
        node = "ecoshop.sell",
        description = "Allows selling",
        wildcardDescription = "Allows selling all items to shops"
    )

    if (permissions.isNotEmpty()) {
        registerTogether(permissions)
    }
}

private fun createMissingPermissions(
    itemIds: Collection<String>,
    node: String,
    description: String,
    wildcardDescription: String
): List<Permission> {
    val pluginManager = Bukkit.getPluginManager()

    val permissions = itemIds.asSequence()
        .distinctBy { it.lowercase() }
        .filter { pluginManager.getPermission("$node.$it") == null }
        .map { Permission("$node.$it", "$description $it", PermissionDefault.TRUE) }
        .toList()

    val registeredWildcard = pluginManager.getPermission("$node.*")
    val wildcard = registeredWildcard ?: Permission("$node.*", wildcardDescription, PermissionDefault.TRUE)
    linkChildren(wildcard, permissions)

    return if (registeredWildcard == null && permissions.isNotEmpty()) permissions + wildcard else permissions
}

private fun linkChildren(wildcard: Permission, permissions: List<Permission>) {
    wildcard.children.putAll(permissions.associate { it.name to true })
}

@Suppress("DEPRECATION")
private fun registerTogether(permissions: List<Permission>) {
    val pluginManager = Bukkit.getPluginManager()

    if (Prerequisite.HAS_PAPER.isMet) {
        pluginManager.addPermissions(permissions)
        return
    }

    with(pluginManager as SimplePluginManager) {
        permissions.forEach { addPermission(it, false) }
        dirtyPermissibles()
    }
}
