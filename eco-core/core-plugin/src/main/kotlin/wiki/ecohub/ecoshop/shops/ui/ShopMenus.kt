package wiki.ecohub.ecoshop.shops.ui

import wiki.ecohub.ecoshop.categories.service.ShopCategory
import wiki.ecohub.ecoshop.categories.ui.CategoryMenus
import wiki.ecohub.ecoshop.core.menu.parentShop
import wiki.ecohub.ecoshop.shops.service.Shop
import wiki.ecohub.game.sound.PlayableSound
import wiki.ecohub.modules.menus.helper.addCustomSlots
import wiki.ecohub.modules.menus.helper.addPage
import wiki.ecohub.modules.menus.helper.addPageChanger
import wiki.ecohub.modules.menus.helper.getGUIRows
import wiki.ecohub.modules.menus.helper.getSlotLocations
import wiki.ecohub.modules.menus.helper.menu
import wiki.ecohub.modules.menus.menu.Menu
import wiki.ecohub.modules.menus.page.PageChanger
import wiki.ecohub.modules.menus.helper.setMask
import wiki.ecohub.ui.text.StringUtils
import java.util.Optional
import java.util.concurrent.ConcurrentHashMap

/** The paged menu of each shop that has `pages`, built the first time it is needed. */
class ShopMenus(
    private val categoryMenus: CategoryMenus,
    private val categories: (String) -> ShopCategory?
) {
    private val menus = ConcurrentHashMap<String, Optional<Menu>>()

    /** The shop's menu, or null if it has no `pages` and opens a category directly. */
    fun menu(shop: Shop): Menu? = menus.computeIfAbsent(shop.id) { Optional.ofNullable(build(shop)) }.orElse(null)

    /** Drops every built menu, for shops that no longer exist after a reload. */
    fun clear() {
        menus.clear()
    }

    private fun build(shop: Shop): Menu? {
        val config = shop.config
        if (!config.has("pages")) {
            return null
        }

        val pages = config.getSubsections("pages")

        return menu(config.getGUIRows()) {
            setTitle(StringUtils.format(config.getString("title")))

            allowChangingHeldItem()

            maxPages(pages.size)

            val pageChangeSound = PlayableSound.create(config.getSubsection("page-change-sound"))

            addPageChanger(config, "forwards-arrow", PageChanger.Direction.FORWARDS, pageChangeSound)
            addPageChanger(config, "backwards-arrow", PageChanger.Direction.BACKWARDS, pageChangeSound)

            for (pageConfig in pages) {
                addPage(pageConfig.getInt("page")) {
                    setMask(pageConfig)

                    for (categoryConfig in pageConfig.getSubsections("categories")) {
                        val category = categories(categoryConfig.getString("id")) ?: continue

                        for (location in categoryConfig.getSlotLocations()) {
                            setSlot(row = location.row, column = location.column, slot = categoryMenus.slot(category))
                        }
                    }

                    addCustomSlots(pageConfig, "")
                }
            }

            onOpen { player, menu -> menu.parentShop[player] = shop }
        }
    }
}
