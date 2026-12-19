package wiki.ecohub.ecoshop.sellwands.service

import wiki.ecohub.ecoshop.core.persistence.ShopKeys
import org.bukkit.OfflinePlayer
import wiki.ecohub.data.PersistentDataKey
import wiki.ecohub.game.entity.player.profile
import java.util.concurrent.ConcurrentHashMap

/** Stores wand period state in the player profile, so it survives restarts and syncs across servers. */
class ProfilePeriodStore : PeriodStore {
    private val usesKeys = ConcurrentHashMap<String, PersistentDataKey<Int>>()

    private val startKeys = ConcurrentHashMap<String, PersistentDataKey<Int>>()

    private fun usesKey(id: String) = usesKeys.computeIfAbsent(id) { ShopKeys.wandPeriodUses(it) }

    private fun startKey(id: String) = startKeys.computeIfAbsent(id) { ShopKeys.wandPeriodStart(it) }

    override fun read(player: OfflinePlayer, wandId: String) =
        PeriodState(uses = player.profile.read(usesKey(wandId)), startSeconds = player.profile.read(startKey(wandId)))

    override fun write(player: OfflinePlayer, wandId: String, state: PeriodState) {
        player.profile.write(usesKey(wandId), state.uses)
        player.profile.write(startKey(wandId), state.startSeconds)
    }
}
