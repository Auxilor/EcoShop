package com.willfp.ecoshop.sellchests.ui

import com.willfp.ecoshop.sellchests.model.ChestKey
import com.willfp.ecoshop.sellchests.service.SellChestType
import com.willfp.ecoshop.selling.model.SellTotals
import com.willfp.ecoshop.selling.ui.SellValueFormat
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
): List<String> = template.map {
    it.replace("%type%", typeName)
        .replace("%owner%", ownerName)
        .replace("%sold_items%", "%,d".format(Locale.ROOT, soldItems))
        .replace("%sold_value%", soldValue)
}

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
            type.hologram.lines,
            type.displayName,
            PlayerUtils.getSavedDisplayName(Bukkit.getOfflinePlayer(owner)),
            totals.units,
            valueFormat.format(totals, null)
        ).map { StringUtils.format(it) }

        holograms.show(key, block.location.add(0.5, type.hologram.height, 0.5), lines)
    }

    fun remove(key: ChestKey) {
        holograms.remove(key)
    }

    fun clear() {
        holograms.clear()
    }
}
