package wiki.ecohub.ecoshop.sellchests.service

import wiki.ecohub.ecoshop.api.chest.SellChestType as ApiSellChestType
import wiki.ecohub.ecoshop.core.error.LoadContext
import wiki.ecohub.ecoshop.sellchests.model.ChestHologramConfig
import wiki.ecohub.ecoshop.sellchests.model.Overflow
import wiki.ecohub.ecoshop.selling.model.SellBypass
import wiki.ecohub.ecoshop.selling.service.ItemFilter
import org.bukkit.Material
import wiki.ecohub.config.Config
import wiki.ecohub.core.plugin.startup.Prerequisite
import wiki.ecohub.game.item.Items

private const val DEFAULT_SELL_INTERVAL = 100
private const val DEFAULT_HOLOGRAM_HEIGHT = 1.5

private val CHEST_BLOCKS = setOf(Material.CHEST, Material.TRAPPED_CHEST, Material.BARREL)

/** A sell chest type from `sellchests/<id>.yml`. */
class SellChestType(
    override val id: String,
    val config: Config,
    val bypass: SellBypass,
    context: LoadContext
) : ApiSellChestType {
    override val displayName: String = config.getFormattedStringOrNull("name") ?: id

    override val block: Material = Material.matchMaterial(config.getStringOrNull("block") ?: "chest")
        ?.takeIf { it in CHEST_BLOCKS }
        ?: run {
            context.violation(
                param = "block",
                message = "[sell chest $id] block must be chest, trapped_chest or barrel; using chest"
            )
            Material.CHEST
        }

    val baseItem = Items.lookup(config.getString("item")).getItem().let { item ->
        if (item.type != block) {
            context.violation(
                param = "item",
                message = "[sell chest $id] item material ${item.type} does not match block $block; using $block"
            )
            if (Prerequisite.HAS_PAPER.isMet) item.withType(block) else item.clone().apply { type = block }
        } else {
            item
        }
    }

    val loreTemplate: List<String> = config.getFormattedStrings("lore")

    val sellInterval = (config.getIntOrNull("sell-interval") ?: DEFAULT_SELL_INTERVAL).coerceAtLeast(1)

    /** Set once shops are loaded; types load before shops so shop items can look them up. */
    @Volatile
    var filter: ItemFilter = ItemFilter.NONE

    val overflow = if (config.getStringOrNull("overflow").equals("stop", ignoreCase = true)) {
        Overflow.STOP
    } else {
        Overflow.KEEP
    }

    val notify = config.getBoolOrNull("notify") != false

    val hologram = config.getSubsection("hologram").let { section ->
        ChestHologramConfig(
            enabled = section.getBoolOrNull("enabled") == true,
            height = section.getDoubleOrNull("height") ?: DEFAULT_HOLOGRAM_HEIGHT,
            lines = section.getStrings("lines")
        )
    }
}
