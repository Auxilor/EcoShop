package wiki.ecohub.ecoshop.sellchests.service

import wiki.ecohub.ecoshop.core.persistence.ShopKeys
import wiki.ecohub.ecoshop.core.text.ShopText
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import wiki.ecohub.core.platform.NumericalPermissions
import wiki.ecohub.core.platform.grantedPermissions
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.entity.player.profile

private const val LIMIT_PREFIX = "ecoshop.sellchest.limit"

internal fun resolveChestLimit(grantedPermissions: Collection<String>, default: Int): Int {
    val limits = NumericalPermissions.values(grantedPermissions, LIMIT_PREFIX).map { it.toInt() }

    return when {
        limits.isEmpty() -> default
        limits.any { it < 0 } -> -1
        else -> limits.max()
    }
}

internal fun canPlaceChest(count: Int, limit: Int): Boolean = limit < 0 || count < limit

private const val DEFAULT_LIMIT = 5

/** How many sell chests each player has placed, and how many they may place. */
class SellChestLimits(
    private val plugin: EcoPlugin,
    private val text: ShopText
) {
    private val countKey = ShopKeys.chestCount()

    fun limitFor(player: Player): Int = resolveChestLimit(
        player.grantedPermissions,
        plugin.configYml.getIntOrNull("sell-chests.default-limit") ?: DEFAULT_LIMIT
    )

    /** [player]'s limit for display: infinite if unlimited, or "?" when they are offline. */
    fun limitText(player: OfflinePlayer): String = player.player?.let { text.count(limitFor(it)) } ?: "?"

    fun count(player: OfflinePlayer): Int = player.profile.read(countKey)

    fun setCount(player: OfflinePlayer, count: Int) {
        player.profile.write(countKey, count.coerceAtLeast(0))
    }

    fun increment(player: OfflinePlayer) {
        setCount(player, count(player) + 1)
    }

    fun decrement(player: OfflinePlayer) {
        setCount(player, count(player) - 1)
    }
}
