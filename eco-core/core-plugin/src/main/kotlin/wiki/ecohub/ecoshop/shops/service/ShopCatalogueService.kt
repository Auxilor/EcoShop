package wiki.ecohub.ecoshop.shops.service

import wiki.ecohub.ecoshop.api.shop.Shop as ApiShop
import wiki.ecohub.ecoshop.api.shop.ShopCategory as ApiShopCategory
import wiki.ecohub.ecoshop.api.shop.ShopsManager
import wiki.ecohub.ecoshop.categories.service.ShopCategory
import org.bukkit.entity.Player

/** The API's view of the loaded shops and categories. */
class ShopCatalogueService(
    private val shops: ShopService
) : ShopsManager {
    override fun getShops(): Collection<Shop> = shops.all()

    override fun getShop(id: String): Shop? = shops.find(id)

    override fun getCategories(): Collection<ShopCategory> = shops.categories.all()

    override fun getCategory(id: String): ShopCategory? = shops.categories.find(id)

    override fun openShop(player: Player, shop: ApiShop): Boolean {
        val loaded = shops.find(shop.id) ?: return false
        return shops.open(player, loaded)
    }

    override fun openCategory(player: Player, category: ApiShopCategory, shop: ApiShop): Boolean {
        val loadedShop = shops.find(shop.id)
        val loadedCategory = shops.categories.find(category.id)
        return loadedShop != null && loadedCategory != null && shops.open(player, loadedShop, loadedCategory)
    }

    override fun rotate(category: ApiShopCategory): Boolean {
        val scheduler = shops.categories.find(category.id)?.scheduler ?: return false
        scheduler.forceRotate()
        return true
    }
}
