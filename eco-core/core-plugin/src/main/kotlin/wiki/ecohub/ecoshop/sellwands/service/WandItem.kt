package wiki.ecohub.ecoshop.sellwands.service

import wiki.ecohub.ecoshop.core.persistence.ShopKeys
import wiki.ecohub.ecoshop.core.text.ShopText
import wiki.ecohub.ecoshop.selling.model.SellTotals
import wiki.ecohub.ecoshop.selling.ui.SellValueFormat
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import org.bukkit.persistence.PersistentDataType
import wiki.ecohub.game.item.fast
import java.util.Locale
import java.util.UUID

internal fun nextWandUses(current: Int): Int =
    if (current < 0) current else (current - 1).coerceAtLeast(0)

/** The values shown in a wand's lore. */
internal data class WandLoreValues(
    val uses: Int,
    val maxUses: Int,
    val multiplier: Double,
    val soldItems: Long = 0,
    val soldValue: String = "0"
)

internal fun renderWandLore(template: List<String>, values: WandLoreValues, infinite: String = "∞"): List<String> {
    fun fmt(value: Int) = if (value < 0) infinite else value.toString()
    return template.map { line ->
        line.replace(oldValue = "%uses%", newValue = fmt(values.uses))
            .replace(oldValue = "%max_uses%", newValue = fmt(values.maxUses))
            .replace(oldValue = "%multiplier%", newValue = values.multiplier.toString())
            .replace(oldValue = "%sold_items%", newValue = "%,d".format(Locale.ROOT, values.soldItems))
            .replace(oldValue = "%sold_value%", newValue = values.soldValue)
    }
}

/** Builds wand items and reads and writes their persistent state. */
class WandItem(
    private val valueFormat: SellValueFormat,
    private val text: ShopText
) {
    fun create(wand: SellWand): ItemStack {
        val stack = wand.baseItem.clone()
        stack.amount = 1
        val meta = stack.itemMeta
        val pdc = meta.persistentDataContainer
        pdc.set(ShopKeys.wandId, PersistentDataType.STRING, wand.id)
        pdc.set(ShopKeys.wandUuid, PersistentDataType.STRING, UUID.randomUUID().toString())
        if (wand.maxUses >= 0) {
            pdc.set(ShopKeys.wandUses, PersistentDataType.INTEGER, wand.maxUses)
        }
        meta.setMaxStackSize(1)
        stack.itemMeta = meta
        stack.fast().setLore(
            renderWandLore(
                template = wand.loreTemplate,
                values = WandLoreValues(uses = wand.maxUses, maxUses = wand.maxUses, multiplier = wand.multiplier),
                infinite = text.infinite
            )
        )
        return stack
    }

    fun isWand(stack: ItemStack?): Boolean = idOf(stack) != null

    /** The wand type id stored on [stack], even if that type no longer exists. */
    fun idOf(stack: ItemStack?): String? =
        stack?.itemMeta?.run { persistentDataContainer.get(ShopKeys.wandId, PersistentDataType.STRING) }

    /** Remaining uses, or -1 for infinite. */
    fun usesOf(stack: ItemStack): Int =
        stack.itemMeta?.run { persistentDataContainer.get(ShopKeys.wandUses, PersistentDataType.INTEGER) } ?: -1

    fun totalsOf(stack: ItemStack): SellTotals =
        SellTotals.decode(
            stack.itemMeta?.run { persistentDataContainer.get(ShopKeys.wandSold, PersistentDataType.STRING) }
        )

    fun setUses(stack: ItemStack, wand: SellWand, uses: Int) {
        write(stack, wand, uses, totalsOf(stack), null)
    }

    /** Stores remaining uses and adds [sold] to the wand's lifetime stats, then re-renders lore. */
    fun recordSale(stack: ItemStack, wand: SellWand, uses: Int, sold: SellTotals, player: Player) {
        write(stack, wand, uses, totalsOf(stack) + sold, player)
    }

    private fun write(stack: ItemStack, wand: SellWand, uses: Int, totals: SellTotals, player: Player?) {
        val meta = stack.itemMeta
        val pdc = meta.persistentDataContainer
        if (uses >= 0) {
            pdc.set(ShopKeys.wandUses, PersistentDataType.INTEGER, uses)
        }
        if (!totals.isEmpty) {
            pdc.set(ShopKeys.wandSold, PersistentDataType.STRING, totals.encode())
        }
        stack.itemMeta = meta
        stack.fast().setLore(
            renderWandLore(
                template = wand.loreTemplate,
                values = WandLoreValues(
                    uses = uses,
                    maxUses = wand.maxUses,
                    multiplier = wand.multiplier,
                    soldItems = totals.units,
                    soldValue = valueFormat.format(totals, player)
                ),
                infinite = text.infinite
            )
        )
    }
}
