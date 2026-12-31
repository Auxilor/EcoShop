package wiki.ecohub.ecoshop.items.service

import org.bukkit.Bukkit
import org.bukkit.OfflinePlayer
import wiki.ecohub.core.platform.profile
import wiki.ecohub.data.PersistentDataKey
import wiki.ecohub.data.profile.Profile
import wiki.ecohub.game.entity.player.profile
import java.util.UUID
import java.util.concurrent.atomic.AtomicReference

/**
 * One shop item's times-bought or times-sold counter, per player and server-wide.
 * Resetting every player happens while saved profiles are scanned, so each player is reset exactly once.
 */
class ItemCounter(
    private val key: PersistentDataKey<Int>,
    private val lock: Any
) {
    private val pending = AtomicReference<MutableSet<UUID>?>()

    fun total(player: OfflinePlayer): Int {
        claimPending(player.uniqueId, player.profile)
        return player.profile.read(key)
    }

    fun global(): Int = Bukkit.getServer().profile.read(key)

    /** Adds [amount] to [player]'s count. The caller holds the item's counter lock. */
    fun addPlayer(player: OfflinePlayer, amount: Int) {
        player.profile.write(key, total(player) + amount)
    }

    /** Adds [amount] to the server-wide count. The caller holds the item's counter lock. */
    fun addGlobal(amount: Int) {
        Bukkit.getServer().profile.write(key, global() + amount)
    }

    /** Sets [player]'s count to 0 and takes it off the server-wide count. */
    fun resetPlayer(player: OfflinePlayer) {
        synchronized(lock) {
            Bukkit.getServer().profile.write(key, global() - total(player))
            player.profile.write(key, 0)
        }
    }

    /**
     * Starts resetting every player. Players are reset with [resetProfile] as the scan
     * reaches them, or on their first count before that, so no count is lost during the scan.
     */
    fun startResetAll(): MutableSet<UUID> = synchronized(lock) {
        Bukkit.getServer().profile.write(key, 0)
        mutableSetOf<UUID>().also { pending.set(it) }
    }

    fun resetProfile(uuid: UUID, profile: Profile, reset: MutableSet<UUID>) {
        if (pending.get() === reset) {
            claim(reset, uuid, profile)
        }
    }

    fun finishResetAll(reset: MutableSet<UUID>) {
        synchronized(lock) {
            pending.compareAndSet(reset, null)
        }
    }

    private fun claimPending(uuid: UUID, profile: Profile) {
        pending.get()?.let { claim(it, uuid, profile) }
    }

    private fun claim(reset: MutableSet<UUID>, uuid: UUID, profile: Profile) {
        synchronized(lock) {
            if (reset.add(uuid)) {
                profile.write(key, 0)
            }
        }
    }
}
