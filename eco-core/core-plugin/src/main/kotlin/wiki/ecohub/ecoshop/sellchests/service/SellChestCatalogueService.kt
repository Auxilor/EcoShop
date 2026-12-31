package wiki.ecohub.ecoshop.sellchests.service

import wiki.ecohub.ecoshop.api.chest.SellChestType as ApiSellChestType
import wiki.ecohub.ecoshop.api.chest.SellChestsManager
import org.bukkit.OfflinePlayer
import org.bukkit.block.Block
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack

/** The API's view of the loaded sell chest types, chest items and placed chests. */
class SellChestCatalogueService(
    private val chests: SellChestService
) : SellChestsManager {
    override fun getTypes(): Collection<SellChestType> = chests.all()

    override fun getType(id: String): SellChestType? = chests.find(id)

    override fun getType(itemStack: ItemStack): SellChestType? = chests.typeOf(itemStack)

    override fun getType(block: Block): SellChestType? = chests.index.get(block)?.let { chests.find(it.typeId) }

    override fun createItem(type: ApiSellChestType): ItemStack? = chests.find(type.id)?.let { chests.items.create(it) }

    override fun getPlacedCount(player: OfflinePlayer): Int = chests.limits.count(player)

    override fun getLimit(player: Player): Int = chests.limits.limitFor(player)
}
