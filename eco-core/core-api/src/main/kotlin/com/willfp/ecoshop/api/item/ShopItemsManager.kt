package com.willfp.ecoshop.api.item

interface ShopItemsManager {
    /** Every loaded shop item, sorted by id. */
    fun getItems(): Collection<ShopItem>

    fun getItem(id: String): ShopItem?
}
