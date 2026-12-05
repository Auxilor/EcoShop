package com.willfp.ecoshop.items.service

import com.willfp.ecoshop.api.sell.SellSource
import com.willfp.ecoshop.core.menu.ShopVenue
import com.willfp.ecoshop.items.model.SellStatus
import com.willfp.ecoshop.selling.service.ListTarget
import com.willfp.ecoshop.selling.service.SellRequest
import com.willfp.ecoshop.selling.service.SellResult
import com.willfp.ecoshop.selling.service.SellService
import com.willfp.ecoshop.selling.service.Seller
import com.willfp.ecoshop.selling.service.playerStorageTarget
import com.willfp.ecoshop.selling.ui.SellMessages
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.price.ConfiguredPrice

/** Sales of one shop item, or of stacks looked up as shop items, through the sell core. */
class ItemSales(
    private val items: ShopItemService,
    private val selling: SellService,
    private val messages: SellMessages
) {
    /** Whether [player] may sell [amount] of [item], ignoring what they hold. */
    fun status(item: ShopItem, player: Player, amount: Int = 1): SellStatus = when {
        item.item == null || item.sellPrice == null -> SellStatus.CANNOT_SELL
        item.sold.total(player) + amount > item.sellLimit -> SellStatus.SOLD_TOO_MANY
        item.sold.global() + amount > item.globalSellLimit -> SellStatus.GLOBAL_SOLD_TOO_MANY
        !item.hasSellPermission(player) -> SellStatus.NO_PERMISSION
        !item.sellConditionsMet(player) -> SellStatus.MISSING_REQUIREMENTS
        else -> SellStatus.ALLOW
    }

    /** Like [status], and also whether [player] holds the item, and [amount] of it if given. */
    fun currentStatus(item: ShopItem, player: Player, amount: Int? = null): SellStatus {
        val base = status(item, player, amount ?: 1)
        if (base != SellStatus.ALLOW) {
            return base
        }

        val held = amountInInventory(item, player)
        return when {
            held == 0 -> SellStatus.DONT_HAVE_ITEM
            amount != null && held < amount -> SellStatus.DONT_HAVE_ENOUGH
            else -> SellStatus.ALLOW
        }
    }

    /** Sells up to [amount] of [item] from [player]'s inventory. */
    fun sell(item: ShopItem, player: Player, amount: Int, venue: ShopVenue? = null): SellResult {
        if (item.sellPrice == null || item.item == null || status(item, player) != SellStatus.ALLOW) {
            return SellResult.EMPTY
        }

        val request = SellRequest(
            seller = Seller.Online(player),
            source = SellSource.MENU,
            target = playerStorageTarget(player),
            maxItems = amount
        )
        val result = selling.sell(request, resolveWith = { stack -> item.takeIf { it.matchesForSale(stack) } })

        if (result.soldUnits > 0) {
            venue?.sellSound?.playTo(player)
        }

        return result
    }

    fun amountInInventory(item: ShopItem, player: Player): Int {
        if (item.item == null) {
            return 0
        }

        return player.inventory.storageContents
            .filterNotNull()
            .filter { item.matchesForSale(it) }
            .sumOf { it.amount }
    }

    fun isSellable(stack: ItemStack, player: Player): Boolean {
        val item = items.byStack(stack) ?: return false
        return currentStatus(item, player, stack.amount) == SellStatus.ALLOW && item.sellPrice != null
    }

    fun unitSellValue(stack: ItemStack, player: Player): ConfiguredPrice {
        val item = items.byStack(stack) ?: return ConfiguredPrice.FREE
        if (currentStatus(item, player, stack.amount) != SellStatus.ALLOW) {
            return ConfiguredPrice.FREE
        }
        return item.sellPrice ?: ConfiguredPrice.FREE
    }

    /** Sells [stack] as [player] and tells them. Returns whether anything sold. */
    fun sellStack(stack: ItemStack, player: Player, venue: ShopVenue? = null): Boolean {
        val item = items.byStack(stack) ?: return false
        if (status(item, player, stack.amount) != SellStatus.ALLOW) {
            return false
        }

        val result = selling.sell(SellRequest(Seller.Online(player), SellSource.ADAPTER, ListTarget(listOf(stack))))
        if (result.soldUnits == 0) {
            return false
        }

        messages.soldItem(player, item.displayName, result)
        venue?.sellSound?.playTo(player)

        if (stack.amount <= 0) {
            stack.type = Material.AIR
        }

        return true
    }

    /** Sells every stack in [stacks] it can as [player] and returns the unsold ones. */
    fun sellAll(stacks: Collection<ItemStack>, player: Player, source: SellSource): Collection<ItemStack> {
        val list = stacks.toList()
        val result = selling.sell(SellRequest(Seller.Online(player), source, ListTarget(list)))

        for (stack in list) {
            if (stack.amount <= 0) {
                stack.type = Material.AIR
            }
        }

        val unsold = list.filter { !it.type.isAir && it.amount > 0 }
        if (result.soldUnits > 0) {
            messages.soldMultiple(player, result)
        }
        return unsold
    }
}
