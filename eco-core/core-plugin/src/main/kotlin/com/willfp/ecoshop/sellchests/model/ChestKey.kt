package com.willfp.ecoshop.sellchests.model

import org.bukkit.Bukkit
import org.bukkit.Location
import org.bukkit.block.Block
import java.util.UUID

private const val CHUNK_SHIFT = 4

/** The position of a sell chest block. */
data class ChestKey(val world: UUID, val x: Int, val y: Int, val z: Int) {
    /** The block, or null if its world or chunk is not loaded. */
    fun block(): Block? {
        val world = Bukkit.getWorld(world) ?: return null
        if (!world.isChunkLoaded(x shr CHUNK_SHIFT, z shr CHUNK_SHIFT)) return null
        return world.getBlockAt(x, y, z)
    }

    fun location(): Location? {
        val world = Bukkit.getWorld(world) ?: return null
        return Location(world, x.toDouble(), y.toDouble(), z.toDouble())
    }

    fun isIn(world: UUID, chunkX: Int, chunkZ: Int): Boolean =
        this.world == world && x shr CHUNK_SHIFT == chunkX && z shr CHUNK_SHIFT == chunkZ

    companion object {
        fun of(block: Block) = ChestKey(world = block.world.uid, x = block.x, y = block.y, z = block.z)
    }
}

/** The type and owner stored on a sell chest block. */
data class SellChestInfo(val typeId: String, val owner: UUID)

/** What a sell chest does when it holds items it cannot sell. */
enum class Overflow {
    KEEP,
    STOP
}

/** A sell chest in a loaded chunk, with the state of its selling. */
class IndexedChest(
    val key: ChestKey,
    val typeId: String,
    val owner: UUID
) {
    @Volatile
    var dirty = true

    @Volatile
    var lastSoldTick = Long.MIN_VALUE / 2

    @Volatile
    var sellsSinceNotify = 0

    @Volatile
    var blockedByUnsellable = false

    @Volatile
    var queued = false
}
