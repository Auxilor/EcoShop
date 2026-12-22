package wiki.ecohub.ecoshop.items.service

import wiki.ecohub.ecoshop.api.item.SellStatus
import wiki.ecohub.ecoshop.api.item.ShopItem as ApiShopItem
import wiki.ecohub.ecoshop.api.sell.SaleLine
import wiki.ecohub.ecoshop.api.sell.SaleQuote
import wiki.ecohub.ecoshop.api.sell.SaleRequest
import wiki.ecohub.ecoshop.api.sell.SaleResult
import wiki.ecohub.ecoshop.api.sell.SaleStacks
import wiki.ecohub.ecoshop.api.sell.SellSource
import wiki.ecohub.ecoshop.api.sell.SellingManager
import wiki.ecohub.ecoshop.selling.model.SellBypass
import wiki.ecohub.ecoshop.selling.service.InventoryTarget
import wiki.ecohub.ecoshop.selling.service.ListTarget
import wiki.ecohub.ecoshop.selling.service.SellQuote
import wiki.ecohub.ecoshop.selling.service.SellRequest
import wiki.ecohub.ecoshop.selling.service.SellService
import wiki.ecohub.ecoshop.selling.service.SellTarget
import wiki.ecohub.ecoshop.selling.service.Seller
import wiki.ecohub.ecoshop.selling.service.playerStorageTarget
import wiki.ecohub.ecoshop.selling.ui.SellMessages
import java.util.UUID
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack

/** What selling to the shop needs that is not a shop item. */
class SellingParts(
    val selling: SellService,
    val messages: SellMessages,
    val openMenu: (Player) -> Unit
)

/** The API's way to sell to the shop, as the sell menus and `/sell` do. */
class ShopSellingService(
    private val items: ShopItemService,
    private val sales: ItemSales,
    private val parts: SellingParts
) : SellingManager {
    override fun getSellStatus(player: Player, item: ApiShopItem, amount: Int): SellStatus {
        val shopItem = items.find(item.id) ?: return SellStatus.CANNOT_SELL
        return sales.currentStatus(shopItem, player, amount)
    }

    override fun isSellable(player: Player, itemStack: ItemStack): Boolean = sales.isSellable(itemStack, player)

    override fun sellItem(player: Player, item: ApiShopItem, amount: Int): Int {
        val shopItem = items.find(item.id) ?: return 0
        return sales.sell(shopItem, player, amount).soldUnits
    }

    override fun sellStack(player: Player, itemStack: ItemStack): Boolean = sales.sellStack(itemStack, player)

    override fun sellInventory(player: Player, source: SellSource): Int {
        val request = SellRequest(Seller.Online(player), source, playerStorageTarget(player))
        val result = parts.selling.sell(request)
        if (result.soldUnits > 0) {
            parts.messages.soldMultiple(player, result)
        }
        return result.soldUnits
    }

    override fun openSellMenu(player: Player) {
        parts.openMenu(player)
    }

    override fun quote(request: SaleRequest): SaleQuote {
        val target = request.stacks.toTarget()
        val bypass = if (request.priceOnly) SellBypass(playerLimits = true, globalLimits = true) else SellBypass.NONE
        val quote = parts.selling.quote(
            SellRequest(
                seller = request.player?.let { Seller.Online(it) } ?: Seller.Offline(nobody()) { true },
                source = request.source,
                target = target,
                extraMultiplier = request.multiplier,
                maxItems = request.maxItems,
                checkPermissions = !request.priceOnly,
                checkConditions = !request.priceOnly,
                bypass = bypass
            )
        )

        return QuotedSale(
            quote = quote,
            player = request.player,
            lines = quote.lines.map { line ->
                SaleLine(
                    item = line.candidate,
                    stacks = line.takes.mapNotNull { take -> target.get(take.index)?.withAmount(take.amount) },
                    units = line.units,
                    value = line.baseValue * line.priceMultiplier,
                    economyValue = line.economyValue
                )
            },
            hasUnsold = quote.unsold.isNotEmpty()
        )
    }

    override fun sell(quote: SaleQuote): SaleResult {
        val quoted = quote as? QuotedSale
        val player = quoted?.player ?: return SaleResult(soldUnits = 0, economyValue = 0.0, display = "")
        val result = parts.selling.commit(quoted.quote)

        return SaleResult(
            soldUnits = result.soldUnits,
            economyValue = result.economyTotal,
            display = parts.messages.display(result, player)
        )
    }

    private fun SaleStacks.toTarget(): SellTarget = when (this) {
        is SaleStacks.Slots -> InventoryTarget(inventory, slots)
        is SaleStacks.Loose -> ListTarget(stacks)
    }

    private fun nobody() = Bukkit.getOfflinePlayer(UUID(0, 0))
}

private class QuotedSale(
    val quote: SellQuote,
    val player: Player?,
    override val lines: List<SaleLine>,
    override val hasUnsold: Boolean
) : SaleQuote

private fun ItemStack.withAmount(amount: Int): ItemStack = clone().also { it.amount = amount }
