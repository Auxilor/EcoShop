package wiki.ecohub.ecoshop.sellchests.ui

import wiki.ecohub.ecoshop.sellchests.model.ChestKey
import wiki.ecohub.ecoshop.sellchests.service.SellChestType
import wiki.ecohub.ecoshop.selling.model.SellTotals
import wiki.ecohub.ecoshop.selling.ui.SellValueFormat
import org.bukkit.Bukkit
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.entity.player.PlayerUtils
import wiki.ecohub.provider.hologram.HologramSet
import wiki.ecohub.ui.text.StringUtils
import java.util.Locale
import java.util.UUID

internal fun renderChestLines(
    template: List<String>,
    typeName: String,
    ownerName: String,
    soldItems: Long,
    soldValue: String
): List<String> = template.map { line ->
    line.replace(oldValue = "%type%", newValue = typeName)
        .replace(oldValue = "%owner%", newValue = ownerName)
        .replace(oldValue = "%sold_items%", newValue = "%,d".format(Locale.ROOT, soldItems))
        .replace(oldValue = "%sold_value%", newValue = soldValue)
}

private const val BLOCK_CENTRE = 0.5

/** One hologram per indexed sell chest whose type has holograms enabled. */
class SellChestHolograms(
    private val plugin: EcoPlugin,
    private val valueFormat: SellValueFormat
) {
    private val holograms = HologramSet<ChestKey>()

    private val globallyEnabled: Boolean
        get() = plugin.configYml.getBoolOrNull("sell-chests.holograms") != false

    /** Creates the chest's hologram, or updates its lines if it already exists. */
    fun show(key: ChestKey, type: SellChestType, owner: UUID, totals: SellTotals) {
        if (!globallyEnabled || !type.hologram.enabled) return
        val block = key.block() ?: return

        val lines = renderChestLines(
            template = type.hologram.lines,
            typeName = type.displayName,
            ownerName = PlayerUtils.getSavedDisplayName(Bukkit.getOfflinePlayer(owner)),
            soldItems = totals.units,
            soldValue = valueFormat.format(totals, null)
        ).map { StringUtils.format(it) }

        holograms.show(key, block.location.add(BLOCK_CENTRE, type.hologram.height, BLOCK_CENTRE), lines)
    }

    fun remove(key: ChestKey) {
        holograms.remove(key)
    }

    fun clear() {
        holograms.clear()
    }
}
