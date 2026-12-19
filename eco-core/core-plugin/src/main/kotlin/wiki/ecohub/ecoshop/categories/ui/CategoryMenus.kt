package wiki.ecohub.ecoshop.categories.ui

import wiki.ecohub.ecoshop.categories.model.SlotPosition
import wiki.ecohub.ecoshop.categories.service.ShopCategory
import wiki.ecohub.ecoshop.core.menu.ShopVenue
import wiki.ecohub.ecoshop.core.menu.kickBack
import wiki.ecohub.ecoshop.core.menu.openAndStack
import wiki.ecohub.ecoshop.core.menu.parentShop
import wiki.ecohub.ecoshop.items.service.ShopItemService
import wiki.ecohub.ecoshop.items.ui.ShopItemMenus
import wiki.ecohub.ecoshop.rotation.ui.RotationSlot
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.entity.runOwned
import wiki.ecohub.game.sound.PlayableSound
import wiki.ecohub.modules.menus.helper.addCustomSlots
import wiki.ecohub.modules.menus.helper.addPage
import wiki.ecohub.modules.menus.helper.addPageChanger
import wiki.ecohub.modules.menus.component.ConfigButton
import wiki.ecohub.modules.menus.component.addComponent
import wiki.ecohub.modules.menus.helper.getConfigItem
import wiki.ecohub.modules.menus.helper.getGUIRows
import wiki.ecohub.modules.menus.helper.menu
import wiki.ecohub.modules.menus.menu.Menu
import wiki.ecohub.modules.menus.helper.onLeftClick
import wiki.ecohub.modules.menus.helper.openMenu
import wiki.ecohub.modules.menus.page.PageChanger
import wiki.ecohub.modules.menus.helper.setMask
import wiki.ecohub.modules.menus.helper.slot
import wiki.ecohub.modules.menus.slot.Slot
import wiki.ecohub.ui.text.StringUtils
import wiki.ecohub.ui.text.formatEco
import java.util.concurrent.ConcurrentHashMap

/** The menu and the shop-menu slot of each category, built the first time they are needed. */
class CategoryMenus(
    private val plugin: EcoPlugin,
    private val items: ShopItemService,
    private val itemMenus: ShopItemMenus
) {
    private val menus = ConcurrentHashMap<String, Menu>()

    private val slots = ConcurrentHashMap<String, Slot>()

    /** The slot that opens [category] from a shop menu. */
    fun slot(category: ShopCategory): Slot = slots.computeIfAbsent(category.id) { buildSlot(category) }

    /** Opens [category] for [player] as if from [shop]'s menu. */
    fun openDirect(player: Player, category: ShopCategory, shop: ShopVenue) {
        if (!mayOpen(player, category)) {
            return
        }
        val menu = menu(category)
        menu.open(player)
        menu.parentShop[player] = shop
    }

    /** Tells players [category] rotated, and redraws it for anyone viewing it. */
    fun onRotated(category: ShopCategory) {
        val categoryId = category.id
        plugin.scheduler.global().run {
            val message = if (category.broadcastOnRotate) {
                plugin.langYml.getMessage("rotated").replace(oldValue = "%category%", newValue = categoryId)
            } else {
                null
            }
            val menu = menus[categoryId]

            for (player in Bukkit.getOnlinePlayers()) {
                player.runOwned(plugin) {
                    if (message != null) {
                        player.sendMessage(message)
                    }
                    if (menu != null && player.isOnline && player.openMenu === menu) {
                        menu.refresh(player)
                    }
                }
            }
        }
    }

    /** Drops every built menu, for categories that no longer exist after a reload. */
    fun clear() {
        menus.clear()
        slots.clear()
    }

    private fun menu(category: ShopCategory): Menu = menus.computeIfAbsent(category.id) { buildMenu(category) }

    private fun mayOpen(player: Player, category: ShopCategory): Boolean {
        val permission = category.permission
        if (permission != null && !player.hasPermission(permission)) {
            player.sendMessage(plugin.langYml.getMessage("no-permission"))
            return false
        }
        return true
    }

    private fun buildSlot(category: ShopCategory): Slot {
        val config = category.config
        return slot({ player, _ ->
            config.getConfigItem(
                name = config.getStringOrNull("name")?.formatEco(player, true),
                lore = config.getStrings("lore").formatEco(player, true)
            )
        }) {
            onLeftClick { player, _, _, previousMenu ->
                if (mayOpen(player, category)) {
                    previousMenu.parentShop[player]?.clickSound?.playTo(player)

                    menu(category).openAndStack(player, previousMenu)
                }
            }
        }
    }

    private fun buildMenu(category: ShopCategory): Menu {
        val config = category.config
        val layout = category.layout
        val pages = config.getSubsections("gui.pages")

        return menu(config.getGUIRows("gui")) {
            setTitle(StringUtils.format(config.getString("gui.title")))

            allowChangingHeldItem()

            maxPages(pages.size)

            val pageChangeSound = PlayableSound.create(config.getSubsection("gui.page-change-sound"))

            addPageChanger(config, "gui.forwards-arrow", PageChanger.Direction.FORWARDS, pageChangeSound)

            addPageChanger(
                config,
                "gui.backwards-arrow",
                PageChanger.Direction.BACKWARDS,
                pageChangeSound,
                hideInactive = true
            )

            for (pageConfig in pages) {
                val pageNumber = pageConfig.getInt("page")

                addPage(pageNumber) {
                    setMask(pageConfig)

                    val backButton = config.getSubsection("gui.backwards-arrow")
                    addComponent(
                        ConfigButton(backButton, state = "active") { player, _, _, menu ->
                            menu.kickBack(player)
                        }
                    )

                    for (item in layout.staticItems.filter { it.page == pageNumber }) {
                        setSlot(row = item.row, column = item.column, slot = itemMenus.slot(item))
                    }

                    for ((position, slot) in rotationSlots(category, pageNumber)) {
                        setSlot(row = position.row, column = position.column, slot = slot)
                    }

                    addCustomSlots(pageConfig, "")
                }
            }
        }
    }

    private fun rotationSlots(category: ShopCategory, page: Int): List<Pair<SlotPosition, Slot>> {
        val scheduler = category.scheduler ?: return emptyList()
        return category.layout.rotationSlots
            .filterKeys { it.page == page }
            .map { (position, index) -> position to RotationSlot(index, items, itemMenus) { scheduler.state } }
    }
}
