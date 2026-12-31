package wiki.ecohub.ecoshop.sellchests.service

import wiki.ecohub.ecoshop.core.persistence.ShopKeys
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.entity.player.profile
import wiki.ecohub.math.NumberUtils

/** Offline-selling permission snapshot and the earnings summary shown on join. */
class OfflineEarnings(
    private val plugin: EcoPlugin
) {
    private val allowedKey = ShopKeys.offlineAllowed()

    private val moneyKey = ShopKeys.offlineMoney()

    private val unitsKey = ShopKeys.offlineUnits()

    fun snapshotPermission(player: Player) {
        player.profile.write(allowedKey, player.hasPermission("ecoshop.sellchest.offline"))
    }

    fun isAllowed(player: OfflinePlayer): Boolean = player.profile.read(allowedKey)

    fun add(player: OfflinePlayer, money: Double, units: Int) {
        if (units <= 0) return
        player.profile.write(moneyKey, player.profile.read(moneyKey) + money)
        player.profile.write(unitsKey, player.profile.read(unitsKey) + units)
    }

    fun flush(player: Player) {
        val money = player.profile.read(moneyKey)
        val units = player.profile.read(unitsKey)
        if (units <= 0) return

        if (plugin.configYml.getBoolOrNull("sell-chests.offline-selling.summary-on-join") != false && money > 0) {
            player.sendMessage(
                plugin.langYml.getMessage("sellchest.offline-summary")
                    .replace(oldValue = "%price%", newValue = NumberUtils.formatWithCommas(money))
                    .replace(oldValue = "%amount%", newValue = units.toString())
            )
        }

        player.profile.write(moneyKey, 0.0)
        player.profile.write(unitsKey, 0)
    }
}
