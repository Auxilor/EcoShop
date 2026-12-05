package com.willfp.ecoshop.sellwands.integration

import com.willfp.ecoshop.core.world.liveState
import com.willfp.ecoshop.sellwands.model.WandProfile
import com.willfp.ecoshop.sellwands.service.SellWandService
import com.willfp.ecoshop.sellwands.ui.WandInspector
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
        if (wands.access.isFiringSynthetic) return
        if (event.hand != EquipmentSlot.HAND) return
        val inspecting = event.action == Action.LEFT_CLICK_BLOCK
        if (!inspecting && event.action != Action.RIGHT_CLICK_BLOCK) return

        val player = event.player
        val stack = player.inventory.itemInMainHand
        if (!wands.items.isWand(stack)) return

        val block = event.clickedBlock ?: return
        val container = block.liveState as? Container ?: return

        val wand = wands.wandOf(stack)
        if (wand == null) {
            event.setUseInteractedBlock(Event.Result.DENY)
            player.sendMessage(plugin.langYml.getMessage("sellwand.invalid"))
            return
        }

        if (!wand.containers.matches(block.type)) return

        if (inspecting) {
            if (!wand.inspect.enabled) return
            event.isCancelled = true
            inspector.inspect(player, block, container, wand)
            return
        }

        if (wand.requireSneak && !player.isSneaking) return

        if (event.useInteractedBlock() == Event.Result.DENY) {
            player.sendMessage(plugin.langYml.getMessage("sellwand.no-access"))
            return
        }

        event.setUseInteractedBlock(Event.Result.DENY)
        event.setUseItemInHand(Event.Result.DENY)

        wands.seller.use(player, block, container, WandProfile.of(wand), consumeFromHand = true)
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    fun onBreak(event: BlockBreakEvent) {
        val wand = wands.wandOf(event.player.inventory.itemInMainHand) ?: return
        if (wand.inspect.enabled && wand.containers.matches(event.block.type)) {
            event.isCancelled = true
        }
    }
}
