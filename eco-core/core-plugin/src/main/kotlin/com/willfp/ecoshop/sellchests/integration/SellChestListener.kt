package com.willfp.ecoshop.sellchests.integration

import com.willfp.ecoshop.core.world.liveState
import com.willfp.ecoshop.sellchests.model.ChestKey
import com.willfp.ecoshop.sellchests.model.SellChestInfo
import com.willfp.ecoshop.sellchests.service.SellChestData
import com.willfp.ecoshop.sellchests.service.SellChestService
import com.willfp.ecoshop.sellchests.service.canPlaceChest
import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.block.Block
import org.bukkit.block.BlockFace
import org.bukkit.block.Container
import org.bukkit.block.data.type.Chest
import org.bukkit.entity.Player
import org.bukkit.event.Event
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.block.Action
import org.bukkit.event.block.BlockBreakEvent
import org.bukkit.event.block.BlockPlaceEvent
import org.bukkit.event.inventory.InventoryCloseEvent
import org.bukkit.event.inventory.InventoryMoveItemEvent
import org.bukkit.event.inventory.InventoryOpenEvent
import org.bukkit.event.player.PlayerInteractEvent
import org.bukkit.event.player.PlayerJoinEvent
import org.bukkit.event.player.PlayerQuitEvent
import org.bukkit.event.world.ChunkLoadEvent
import org.bukkit.event.world.ChunkUnloadEvent
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.entity.player.PlayerUtils

class SellChestListener(
    private val plugin: EcoPlugin,
    private val chests: SellChestService
) : Listener {
    private val horizontal = listOf(BlockFace.NORTH, BlockFace.SOUTH, BlockFace.EAST, BlockFace.WEST)

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    fun onPlaceCheck(event: BlockPlaceEvent) {
        val typeId = chests.items.typeIdOf(event.itemInHand) ?: return
        val player = event.player
        val type = chests.find(typeId)

        if (type == null) {
            event.isCancelled = true
            player.sendMessage(plugin.langYml.getMessage("sellchest.invalid-type"))
            return
        }

        if (!player.hasPermission("ecoshop.sellchest.place")) {
            event.isCancelled = true
            player.sendMessage(plugin.langYml.getMessage("no-permission"))
            return
        }

        val limit = chests.limits.limitFor(player)
        if (!canPlaceChest(chests.limits.count(player), limit)) {
            event.isCancelled = true
            player.sendMessage(
                plugin.langYml.getMessage("sellchest.limit-reached").replace(
                    oldValue = "%limit%",
                    newValue = limit.toString()
                )
            )
        }
    }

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
            return
        }

        if (block.type == Material.CHEST || block.type == Material.TRAPPED_CHEST) {
            if (horizontal.any { chests.index.get(block.getRelative(it)) != null }) {
                forceSingleNextTick(block)
            }
        }
    }

    private fun forceSingleNextTick(block: Block) {
        plugin.scheduler.at(block.location).runLater(1) {
            for (target in listOf(block) + horizontal.map { block.getRelative(it) }) {
                val data = target.blockData as? Chest ?: continue
                if (data.type != Chest.Type.SINGLE) {
                    data.type = Chest.Type.SINGLE
                    target.setBlockData(data, false)
                }
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    fun onBreakCheck(event: BlockBreakEvent) {
        val info = SellChestData.read(event.block) ?: return
        if (!mayManage(event.player, info)) {
            event.isCancelled = true
            event.player.sendMessage(
                plugin.langYml.getMessage("sellchest.not-owner")
                    .replace(
                        oldValue = "%owner%",
                        newValue = PlayerUtils.getSavedDisplayName(Bukkit.getOfflinePlayer(info.owner))
                    )
            )
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun onBreak(event: BlockBreakEvent) {
        val info = SellChestData.read(event.block) ?: return
        event.isDropItems = false
        removeChest(event.block, info)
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
            removeChest(block, info)
            block.type = Material.AIR
        }

        return true
    }

    /** Drops contents and the sell chest item, updates count and index. Caller removes the block. */
    private fun removeChest(block: Block, info: SellChestInfo) {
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
        chests.index.remove(ChestKey.of(block))
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    fun onOpen(event: InventoryOpenEvent) {
        val block = event.inventory.location?.block ?: return
        val info = SellChestData.read(block) ?: return
        val player = event.player as? Player ?: return
        if (!mayManage(player, info)) {
            event.isCancelled = true
            player.sendMessage(
                plugin.langYml.getMessage("sellchest.not-owner")
                    .replace(
                        oldValue = "%owner%",
                        newValue = PlayerUtils.getSavedDisplayName(Bukkit.getOfflinePlayer(info.owner))
                    )
            )
        }
    }

    /** Denies non-owners at NORMAL so sell wands (HIGH) and the sell_container access check see DENY. */
    @EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = false)
    fun onInteract(event: PlayerInteractEvent) {
        if (event.action != Action.RIGHT_CLICK_BLOCK) return
        val block = event.clickedBlock ?: return
        val info = SellChestData.read(block) ?: return
        if (!mayManage(event.player, info)) {
            event.setUseInteractedBlock(Event.Result.DENY)
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    fun onHopperMove(event: InventoryMoveItemEvent) {
        val location = event.destination.location ?: return
        val chest = chests.index.get(location.block) ?: return

        if (chest.blockedByUnsellable) {
            event.isCancelled = true
            return
        }

        plugin.scheduler.at(location).runLater(1) {
            chests.index.markDirty(chest.key)
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    fun onClose(event: InventoryCloseEvent) {
        val location = event.inventory.location ?: return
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

    @EventHandler
    fun onChunkLoad(event: ChunkLoadEvent) = chests.index.scanChunk(event.chunk)

    @EventHandler
    fun onChunkUnload(event: ChunkUnloadEvent) = chests.index.unloadChunk(event.chunk)

    private fun mayManage(player: Player, info: SellChestInfo) =
        player.uniqueId == info.owner || player.hasPermission("ecoshop.sellchest.bypass-owner")
}
