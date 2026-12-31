package wiki.ecohub.ecoshop.sellwands.ui

import wiki.ecohub.ecoshop.selling.service.SellService
import wiki.ecohub.ecoshop.selling.ui.SellValueFormat
import wiki.ecohub.ecoshop.sellwands.integration.ContainerAccess
import wiki.ecohub.ecoshop.sellwands.model.InspectDisplay
import wiki.ecohub.ecoshop.sellwands.model.WandInspectConfig
import wiki.ecohub.ecoshop.sellwands.model.WandProfile
import wiki.ecohub.ecoshop.sellwands.service.SellWand
import wiki.ecohub.ecoshop.sellwands.service.WandSeller
import org.bukkit.block.Block
import org.bukkit.block.Container
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.provider.hologram.Hologram
import wiki.ecohub.provider.hologram.HologramManager
import wiki.ecohub.provider.hologram.HologramOptions
import wiki.ecohub.ui.text.StringUtils
import java.util.Locale
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/** Previews what a wand would sell, without selling. No uses, cooldown, period use or counters. */
class WandInspector(
    private val plugin: EcoPlugin,
    private val selling: SellService,
    private val access: ContainerAccess,
    private val valueFormat: SellValueFormat
) {
    private val holograms = ConcurrentHashMap<UUID, Hologram>()

    fun inspect(player: Player, block: Block, container: Container, wand: SellWand) {
        if (!player.hasPermission("ecoshop.sellwand.use")) {
            player.sendMessage(plugin.langYml.getMessage("sellwand.no-permission"))
            return
        }
        if (!access.canAccess(player, block)) {
            player.sendMessage(plugin.langYml.getMessage("sellwand.no-access"))
            return
        }

        val quote = selling.quote(WandSeller.requestFor(player, container, WandProfile.from(wand)))
        val totals = quote.totals()
        val amount = "%,d".format(Locale.ROOT, totals.units)
        val price = valueFormat.format(totals, player)
        val unsold = quote.unsold
            .map { it.index }
            .distinct()
            .size
            .toString()

        fun fill(text: String) = text
            .replace(oldValue = "%amount%", newValue = amount)
            .replace(oldValue = "%price%", newValue = price)
            .replace(oldValue = "%unsold%", newValue = unsold)

        val config = wand.inspect
        if (config.display != InspectDisplay.HOLOGRAM) {
            player.sendMessage(fill(plugin.langYml.getMessage("sellwand.inspect")))
        }
        if (config.display != InspectDisplay.MESSAGE) {
            showHologram(player, block, config, config.lines.map { StringUtils.format(fill(it), player) })
        }
    }

    private fun showHologram(player: Player, block: Block, config: WandInspectConfig, lines: List<String>) {
        holograms.remove(player.uniqueId)?.remove()

        val hologram = HologramManager.createHologram(
            block.location.add(0.5, config.height, 0.5),
            HologramOptions.builder().contents(lines).visibleByDefault(false).build()
        )
        hologram.show(player)
        holograms[player.uniqueId] = hologram

        plugin.scheduler.atLocation(block.location).runLater(config.durationTicks.toLong()) {
            if (holograms.remove(player.uniqueId, hologram)) {
                hologram.remove()
            }
        }
    }

    fun clear() {
        for (key in holograms.keys) {
            holograms.remove(key)?.remove()
        }
    }
}
