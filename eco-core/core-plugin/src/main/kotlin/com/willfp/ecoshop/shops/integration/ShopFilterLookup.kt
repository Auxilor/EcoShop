package com.willfp.ecoshop.shops.integration

import com.willfp.ecoshop.items.service.ShopItemService
import com.willfp.ecoshop.selling.service.FilterLookup
import com.willfp.ecoshop.shops.service.ShopService

/** Sell filter lookups over the loaded shops, categories and items. */
class ShopFilterLookup(
    private val shops: ShopService,
    private val items: ShopItemService
) : FilterLookup {
    override fun shopCategories(shopId: String): Set<String>? = shops.find(shopId)?.categoryIds

    override fun categoryExists(id: String): Boolean = shops.categories.find(id) != null

    override fun shopItemExists(id: String): Boolean = items.find(id) != null
}
