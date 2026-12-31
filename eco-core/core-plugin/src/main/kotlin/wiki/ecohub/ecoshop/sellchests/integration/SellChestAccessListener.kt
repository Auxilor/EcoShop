package wiki.ecohub.ecoshop.sellchests.integration

import wiki.ecohub.ecoshop.sellchests.model.SellChestInfo
import wiki.ecohub.ecoshop.sellchests.service.SellChestData
import wiki.ecohub.ecoshop.sellchests.service.SellChestService
import wiki.ecohub.ecoshop.sellchests.service.canPlaceChest
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import org.bukkit.event.Event
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.block.Action
import org.bukkit.event.block.BlockBreakEvent
import org.bukkit.event.block.BlockPlaceEvent
import org.bukkit.event.inventory.InventoryOpenEvent
import org.bukkit.event.player.PlayerInteractEvent
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.entity.player.PlayerUtils
import wiki.ecohub.game.item.locationOrNull

/** Stops players placing sell chests they may not place, and using sell chests they do not own. */
class SellChestAccessListener(
    private val plugin: EcoPlugin,
    private val chests: SellChestService
) : Listener {
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    fun onPlaceCheck(event: BlockPlaceEvent) {
        val typeId = chests.items.typeIdOf(event.itemInHand) ?: return
        val player = event.player

        val denial = when {
            chests.find(typeId) == null -> plugin.langYml.getMessage("sellchest.invalid-type")
            !player.hasPermission("ecoshop.sellchest.place") -> plugin.langYml.getMessage("no-permission")
            else -> limitDenial(player)
        }

        if (denial != null) {
            event.isCancelled = true
            player.sendMessage(denial)
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    fun onBreakCheck(event: BlockBreakEvent) {
        val info = SellChestData.read(event.block) ?: return
        if (!mayManage(event.player, info)) {
            event.isCancelled = true
            event.player.sendMessage(notOwnerMessage(info))
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    fun onOpen(event: InventoryOpenEvent) {
        val info = event.inventory.locationOrNull?.run { SellChestData.read(block) }
        val player = event.player as? Player

        if (info != null && player != null && !mayManage(player, info)) {
            event.isCancelled = true
            player.sendMessage(notOwnerMessage(info))
        }
    }

    /** Denies non-owners at NORMAL so sell wands (HIGH) and the sell_container access check see DENY. */
    @EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = false)
    fun onInteract(event: PlayerInteractEvent) {
        val info = event.clickedBlock
            ?.takeIf { event.action == Action.RIGHT_CLICK_BLOCK }
            ?.let { SellChestData.read(it) }

        if (info != null && !mayManage(event.player, info)) {
            event.setUseInteractedBlock(Event.Result.DENY)
        }
    }

    private fun limitDenial(player: Player): String? {
        val limit = chests.limits.limitFor(player)

        return if (canPlaceChest(chests.limits.count(player), limit)) {
            null
        } else {
            plugin.langYml.getMessage("sellchest.limit-reached")
                .replace(oldValue = "%limit%", newValue = limit.toString())
        }
    }

    private fun notOwnerMessage(info: SellChestInfo): String =
        plugin.langYml.getMessage("sellchest.not-owner")
            .replace(
                oldValue = "%owner%",
                newValue = PlayerUtils.getSavedDisplayName(Bukkit.getOfflinePlayer(info.owner))
            )

    private fun mayManage(player: Player, info: SellChestInfo) =
        player.uniqueId == info.owner || player.hasPermission("ecoshop.sellchest.bypass-owner")
}
