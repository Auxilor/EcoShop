package wiki.ecohub.ecoshop.api.shop

import org.bukkit.entity.Player

/** Every loaded shop and category. */
interface ShopsManager {
    /** Every loaded shop, sorted by id. */
    fun getShops(): Collection<Shop>

    /** The loaded shop with [id], or null when there is none. */
    fun getShop(id: String): Shop?

    /** Every loaded category, sorted by id. */
    fun getCategories(): Collection<ShopCategory>

    /** The loaded category with [id], or null when there is none. */
    fun getCategory(id: String): ShopCategory?

    /**
     * Opens [shop] for [player] as its command does: its menu, or its `direct-category`.
     *
     * @return False when the shop has neither, or is not loaded.
     */
    fun openShop(player: Player, shop: Shop): Boolean

    /**
     * Opens [category] for [player] as if from [shop]'s menu, with [shop]'s sounds, as the
     * `open_shop` effect does. A player without the category's permission is told so.
     *
     * @return False when the shop or category is not loaded.
     */
    fun openCategory(player: Player, category: ShopCategory, shop: Shop): Boolean

    /**
     * Rotates [category] now, as `/ecoshop rotate` does.
     *
     * @return False when the category does not rotate.
     */
    fun rotate(category: ShopCategory): Boolean
}
