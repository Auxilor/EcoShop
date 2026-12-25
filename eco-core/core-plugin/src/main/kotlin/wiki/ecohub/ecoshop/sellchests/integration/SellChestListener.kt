package wiki.ecohub.ecoshop.sellchests.integration

import wiki.ecohub.ecoshop.core.world.liveState
import wiki.ecohub.ecoshop.sellchests.model.ChestKey
import wiki.ecohub.ecoshop.sellchests.model.SellChestInfo
import wiki.ecohub.ecoshop.sellchests.service.SellChestData
import wiki.ecohub.ecoshop.sellchests.service.SellChestService
import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.block.Block
import org.bukkit.block.BlockFace
import org.bukkit.block.Container
import org.bukkit.block.data.type.Chest
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.block.BlockBreakEvent
import org.bukkit.event.block.BlockPlaceEvent
import org.bukkit.event.inventory.InventoryCloseEvent
import org.bukkit.event.inventory.InventoryMoveItemEvent
import org.bukkit.event.player.PlayerJoinEvent
import org.bukkit.event.player.PlayerQuitEvent
import org.bukkit.event.world.ChunkLoadEvent
import org.bukkit.event.world.ChunkUnloadEvent
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.item.locationOrNull

class SellChestListener(
    private val plugin: EcoPlugin,
    private val chests: SellChestService
) : Listener {
    private val horizontal = listOf(BlockFace.NORTH, BlockFace.SOUTH, BlockFace.EAST, BlockFace.WEST)

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun onPlace(event: BlockPlaceEvent) {
        val block = event.blockPlaced
        val type = chests.typeOf(event.itemInHand)

        if (type != null) {
            SellChestData.write(block, type.id, event.player.uniqueId)
            SellChestData.writeTotals(block, chests.items.totalsOf(event.itemInHand))
            chests.limits.increment(event.player)
            chests.index.add(block, SellChestInfo(type.id, event.player.uniqueId))
            forceSingleNextTick(block)
        } else if ((block.type == Material.CHEST || block.type == Material.TRAPPED_CHEST) &&
            horizontal.any { chests.index.get(block.getRelative(it)) != null }
        ) {
            forceSingleNextTick(block)
        }
    }

    private fun forceSingleNextTick(block: Block) {
        plugin.scheduler.atLocation(block.location).runLater(1) {
            for (target in listOf(block) + horizontal.map { block.getRelative(it) }) {
                val data = target.blockData as? Chest ?: continue
                if (data.type != Chest.Type.SINGLE) {
                    data.type = Chest.Type.SINGLE
                    target.setBlockData(data, false)
                }
            }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun onBreak(event: BlockBreakEvent) {
        val info = SellChestData.read(event.block) ?: return
        event.isDropItems = false
        dropAndUnregister(event.block, info)
    }

    /**
     * Keep a sell chest an explosion reaches standing, or, when `sell-chests.explosion-proof` is
     * off, remove it and drop its contents and item.
     *
     * @param block The sell chest block.
     * @return Always true, which takes the block out of the explosion.
     */
    fun explode(block: Block): Boolean {
        val info = SellChestData.read(block) ?: return true

        if (plugin.configYml.getBoolOrNull("sell-chests.explosion-proof") == false) {
            dropAndUnregister(block, info)
            block.type = Material.AIR
        }

        return true
    }

    private fun dropAndUnregister(block: Block, info: SellChestInfo) {
        val location = block.location.add(0.5, 0.5, 0.5)
        val container = block.liveState as? Container
        if (container != null) {
            for (stack in container.inventory.contents.filterNotNull()) {
                if (!stack.type.isAir) block.world.dropItemNaturally(location, stack)
            }
            container.inventory.clear()
        }

        chests.find(info.typeId)?.let {
            block.world.dropItemNaturally(location, chests.items.create(it, SellChestData.readTotals(block)))
        }

        chests.limits.decrement(Bukkit.getOfflinePlayer(info.owner))
        chests.index.remove(ChestKey.from(block))
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    fun onHopperMove(event: InventoryMoveItemEvent) {
        val location = event.destination.location ?: return
        val chest = chests.index.get(location.block) ?: return

        if (chest.blockedByUnsellable) {
            event.isCancelled = true
        } else {
            plugin.scheduler.atLocation(location).runLater(1) {
                chests.index.markDirty(chest.key)
            }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    fun onClose(event: InventoryCloseEvent) {
        val location = event.inventory.locationOrNull ?: return
        val chest = chests.index.get(location.block) ?: return
        chest.blockedByUnsellable = false
        chest.dirty = true
    }

    @EventHandler
    fun onJoin(event: PlayerJoinEvent) {
        chests.earnings.snapshotPermission(event.player)
        chests.earnings.flush(event.player)
        chests.index.markOwnerDirty(event.player.uniqueId)
    }

    @EventHandler
    fun onQuit(event: PlayerQuitEvent) {
        chests.earnings.snapshotPermission(event.player)
    }

    /**
     * Scans the chunk a tick later: on Spigot, reading its block entities during the event
     * updates the chunk tickets while the server is already updating them, which crashes it.
     */
    @EventHandler
    fun onChunkLoad(event: ChunkLoadEvent) {
        val chunk = event.chunk

        plugin.scheduler.atChunk(chunk.world, chunkX = chunk.x, chunkZ = chunk.z).run {
            if (chunk.isLoaded) {
                chests.index.scanChunk(chunk)
            }
        }
    }

    @EventHandler
    fun onChunkUnload(event: ChunkUnloadEvent) {
        chests.index.unloadChunk(event.chunk)
    }
}
