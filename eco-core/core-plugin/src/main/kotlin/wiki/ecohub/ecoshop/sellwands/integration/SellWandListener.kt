package wiki.ecohub.ecoshop.sellwands.integration

import wiki.ecohub.ecoshop.core.world.liveState
import wiki.ecohub.ecoshop.sellwands.model.WandProfile
import wiki.ecohub.ecoshop.sellwands.service.SellWand
import wiki.ecohub.ecoshop.sellwands.service.SellWandService
import wiki.ecohub.ecoshop.sellwands.ui.WandInspector
import org.bukkit.block.Block
import org.bukkit.block.Container
import org.bukkit.event.Event
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.block.Action
import org.bukkit.event.block.BlockBreakEvent
import org.bukkit.event.player.PlayerInteractEvent
import org.bukkit.inventory.EquipmentSlot
import wiki.ecohub.core.plugin.EcoPlugin

/** Sells or previews a container when a player clicks it with a sell wand. */
class SellWandListener(
    private val plugin: EcoPlugin,
    private val wands: SellWandService,
    private val inspector: WandInspector
) : Listener {
    @EventHandler(priority = EventPriority.HIGH)
    fun onInteract(event: PlayerInteractEvent) {
        val stack = event.player.inventory.itemInMainHand
        val block = event.clickedBlock?.takeIf { isWandClick(event) && wands.items.isWand(stack) }
        val container = block?.liveState as? Container

        if (block != null && container != null) {
            val wand = wands.wandOf(stack)

            if (wand == null) {
                event.setUseInteractedBlock(Event.Result.DENY)
                event.player.sendMessage(plugin.langYml.getMessage("sellwand.invalid"))
            } else if (wand.containers.matches(block.type)) {
                useOrInspect(event, block, container, wand)
            }
        }
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    fun onBreak(event: BlockBreakEvent) {
        val wand = wands.wandOf(event.player.inventory.itemInMainHand) ?: return
        if (wand.inspect.enabled && wand.containers.matches(event.block.type)) {
            event.isCancelled = true
        }
    }

    private fun isWandClick(event: PlayerInteractEvent): Boolean {
        val blockClick = event.action == Action.LEFT_CLICK_BLOCK || event.action == Action.RIGHT_CLICK_BLOCK
        return !wands.access.isFiringSynthetic && event.hand == EquipmentSlot.HAND && blockClick
    }

    private fun useOrInspect(event: PlayerInteractEvent, block: Block, container: Container, wand: SellWand) {
        val player = event.player

        if (event.action == Action.LEFT_CLICK_BLOCK) {
            if (wand.inspect.enabled) {
                event.isCancelled = true
                inspector.inspect(player, block, container, wand)
            }
        } else if (!wand.requireSneak || player.isSneaking) {
            useWand(event, block, container, wand)
        }
    }

    private fun useWand(event: PlayerInteractEvent, block: Block, container: Container, wand: SellWand) {
        val player = event.player

        if (event.useInteractedBlock() == Event.Result.DENY) {
            player.sendMessage(plugin.langYml.getMessage("sellwand.no-access"))
        } else {
            event.setUseInteractedBlock(Event.Result.DENY)
            event.setUseItemInHand(Event.Result.DENY)

            wands.seller.use(player, block, container, WandProfile.from(wand), consumeFromHand = true)
        }
    }
}
