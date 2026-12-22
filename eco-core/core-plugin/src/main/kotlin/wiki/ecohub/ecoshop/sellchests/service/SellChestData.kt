package wiki.ecohub.ecoshop.sellchests.service

import wiki.ecohub.ecoshop.core.persistence.ShopKeys
import wiki.ecohub.ecoshop.core.world.editTileState
import wiki.ecohub.ecoshop.core.world.liveState
import wiki.ecohub.ecoshop.sellchests.model.SellChestInfo
import wiki.ecohub.ecoshop.selling.model.SellTotals
import org.bukkit.block.Block
import org.bukkit.block.BlockState
import org.bukkit.block.TileState
import org.bukkit.persistence.PersistentDataType
import java.util.UUID

/** Sell chest identity stored on the block entity, so it lives with the world. */
object SellChestData {
    fun read(block: Block): SellChestInfo? = read(block.liveState)

    fun read(state: BlockState): SellChestInfo? {
        val pdc = (state as? TileState)?.persistentDataContainer
        val type = pdc?.get(ShopKeys.chestType, PersistentDataType.STRING)
        val owner = type?.let { pdc.get(ShopKeys.chestOwner, PersistentDataType.STRING) }
            ?.let { runCatching { UUID.fromString(it) }.getOrNull() }
        return if (type != null && owner != null) SellChestInfo(type, owner) else null
    }

    fun write(block: Block, typeId: String, owner: UUID) {
        block.editTileState { state ->
            state.persistentDataContainer.set(ShopKeys.chestType, PersistentDataType.STRING, typeId)
            state.persistentDataContainer.set(ShopKeys.chestOwner, PersistentDataType.STRING, owner.toString())
        }
    }

    fun readTotals(block: Block): SellTotals {
        val pdc = (block.liveState as? TileState)?.persistentDataContainer ?: return SellTotals.EMPTY
        return SellTotals.decode(pdc.get(ShopKeys.chestSold, PersistentDataType.STRING))
    }

    fun writeTotals(block: Block, totals: SellTotals) {
        block.editTileState { state ->
            if (totals.isEmpty) {
                state.persistentDataContainer.remove(ShopKeys.chestSold)
            } else {
                state.persistentDataContainer.set(ShopKeys.chestSold, PersistentDataType.STRING, totals.encode())
            }
        }
    }
}
