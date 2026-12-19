package wiki.ecohub.ecoshop.sellchests.service

import wiki.ecohub.ecoshop.core.persistence.ShopKeys
import wiki.ecohub.ecoshop.selling.model.SellTotals
import wiki.ecohub.ecoshop.selling.ui.SellValueFormat
import org.bukkit.inventory.ItemStack
import org.bukkit.persistence.PersistentDataType
import wiki.ecohub.game.item.fast
import java.util.Locale

/** Builds sell chest items and reads their type and lifetime stats. */
class SellChestItem(
    private val valueFormat: SellValueFormat
) {
    fun create(type: SellChestType, totals: SellTotals = SellTotals.EMPTY): ItemStack {
        val stack = type.baseItem.clone()
        stack.amount = 1
        val meta = stack.itemMeta
        meta.persistentDataContainer.set(ShopKeys.chestType, PersistentDataType.STRING, type.id)
        if (!totals.isEmpty) {
            meta.persistentDataContainer.set(ShopKeys.chestSold, PersistentDataType.STRING, totals.encode())
        }
        stack.itemMeta = meta
        if (type.loreTemplate.isNotEmpty()) {
            stack.fast().setLore(
                type.loreTemplate.map { line ->
                    line.replace(oldValue = "%sold_items%", newValue = "%,d".format(Locale.ROOT, totals.units))
                        .replace(oldValue = "%sold_value%", newValue = valueFormat.format(totals, null))
                }
            )
        }
        return stack
    }

    fun totalsOf(stack: ItemStack?): SellTotals =
        SellTotals.decode(
            stack?.itemMeta?.run { persistentDataContainer.get(ShopKeys.chestSold, PersistentDataType.STRING) }
        )

    fun typeIdOf(stack: ItemStack?): String? =
        stack?.itemMeta?.run { persistentDataContainer.get(ShopKeys.chestType, PersistentDataType.STRING) }
}
