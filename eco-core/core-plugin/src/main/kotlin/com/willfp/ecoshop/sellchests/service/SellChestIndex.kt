package com.willfp.ecoshop.sellchests.service

import com.willfp.ecoshop.core.world.liveTileEntities
import com.willfp.ecoshop.sellchests.model.ChestKey
import com.willfp.ecoshop.sellchests.model.IndexedChest
import com.willfp.ecoshop.sellchests.model.SellChestInfo
import com.willfp.ecoshop.sellchests.ui.SellChestHolograms
import org.bukkit.Chunk
import org.bukkit.block.Block
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.plugin.startup.Prerequisite
import wiki.ecohub.game.world.forEachLoadedChunk
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/** Sell chests in loaded chunks. Rebuilt from block data on chunk load, so nothing is persisted. */
class SellChestIndex(
    private val plugin: EcoPlugin,
    private val holograms: SellChestHolograms,
    private val types: (String?) -> SellChestType?
) {
    private val chests: MutableMap<ChestKey, IndexedChest> =
        if (Prerequisite.HAS_FOLIA.isMet) ConcurrentHashMap() else LinkedHashMap()

    fun add(block: Block, info: SellChestInfo): IndexedChest {
        val key = ChestKey.of(block)
        return chests.computeIfAbsent(key) {
            types(info.typeId)?.let { type ->
                holograms.show(key, type, info.owner, SellChestData.readTotals(block))
            }
            IndexedChest(key, info.typeId, info.owner)
        }
    }

    fun remove(key: ChestKey) {
        chests.remove(key)
        holograms.remove(key)
    }

    fun get(key: ChestKey): IndexedChest? = chests[key]

    fun get(block: Block): IndexedChest? = chests[ChestKey.of(block)]

    fun markDirty(key: ChestKey) {
        chests[key]?.dirty = true
    }

    fun markOwnerDirty(owner: UUID) {
        chests.values.filter { it.owner == owner }.forEach { it.dirty = true }
    }

    fun markAllDirty() {
        chests.values.forEach { it.dirty = true }
    }

    fun dirty(): List<IndexedChest> = chests.values.filter { it.dirty }

    fun scanChunk(chunk: Chunk) {
        for (state in chunk.liveTileEntities) {
            val info = SellChestData.read(state) ?: continue
            add(state.block, info)
        }
    }

    fun unloadChunk(chunk: Chunk) {
        val uid = chunk.world.uid
        val iterator = chests.keys.iterator()
        while (iterator.hasNext()) {
            val key = iterator.next()
            if (key.isIn(world = uid, chunkX = chunk.x, chunkZ = chunk.z)) {
                iterator.remove()
                holograms.remove(key)
            }
        }
    }

    /**
     * Rebuild the index from every loaded chunk, each read on the thread that owns it.
     */
    fun rescanLoaded() {
        chests.clear()
        holograms.clear()
        forEachLoadedChunk(plugin, ::scanChunk)
    }
}
