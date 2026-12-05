package com.willfp.ecoshop.items.service

import com.willfp.ecoshop.api.item.ShopItemsManager
import org.bukkit.inventory.ItemStack
import wiki.ecohub.data.cache.EcoCache
import wiki.ecohub.game.item.HashedItem
import java.time.Duration
import java.util.Optional
import java.util.concurrent.ConcurrentHashMap

private const val STACK_CACHE_SECONDS = 5L

/** Every shop item in every category, by id, with a short-lived lookup from item stacks. */
class ShopItemService : ShopItemsManager {
    private val items = ConcurrentHashMap<String, ShopItem>()

    private val stackCache = EcoCache.builder<HashedItem, Optional<ShopItem>>()
        .expireAfterAccess(Duration.ofSeconds(STACK_CACHE_SECONDS))
        .build()

    /** Adds [item], replacing any item with its id. */
    fun register(item: ShopItem) {
        items[item.id] = item
        stackCache.invalidateAll()
    }

    fun clear() {
        items.clear()
        stackCache.invalidateAll()
    }

    fun all(): Collection<ShopItem> = items.values

    fun find(id: String?): ShopItem? = id?.let { items[it] }

    /** The first shop item whose item matches [stack]. */
    fun byStack(stack: ItemStack): ShopItem? = stackCache.get(HashedItem.of(stack)) {
        Optional.ofNullable(items.values.firstOrNull { item -> item.item?.matches(stack) == true })
    }.orElse(null)

    override fun getItems(): Collection<ShopItem> = items.values.sortedBy { it.id }

    override fun getItem(id: String): ShopItem? = items[id]
}
