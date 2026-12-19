package wiki.ecohub.ecoshop.shops.service

import wiki.ecohub.ecoshop.api.shop.Shop as ApiShop
import wiki.ecohub.ecoshop.core.menu.ShopVenue
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import wiki.ecohub.config.Config
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.entity.player.PlayerUtils
import wiki.ecohub.game.entity.runOwned
import wiki.ecohub.game.sound.PlayableSound
import wiki.ecohub.ui.text.formatEco

/** A shop from `shops/<id>.yml`: its command, sounds and pages of categories. */
class Shop(
    override val id: String,
    val config: Config,
    private val plugin: EcoPlugin
) : ShopVenue, ApiShop {
    override val clickSound = PlayableSound.create(config.getSubsection("click-sound"))

    override val buySound = PlayableSound.create(config.getSubsection("buy-sound"))

    override val sellSound = PlayableSound.create(config.getSubsection("sell-sound"))

    private val broadcastSound = PlayableSound.create(config.getSubsection("buy-broadcasts.sound"))

    val isBroadcasting = config.getBool("buy-broadcasts.enabled")

    override val commandName: String = config.getString("command")

    /** The category the shop command opens directly, when the shop has no pages. */
    val directCategoryId: String? = config.getStringOrNull("direct-category")

    /** Ids of every category placed in this shop, used by sell filter `shops` scoping. */
    override val categoryIds: Set<String> = buildSet {
        directCategoryId?.let { add(it) }
        for (page in config.getSubsections("pages")) {
            for (category in page.getSubsections("categories")) {
                add(category.getString("id"))
            }
        }
    }

    override fun announcePurchase(player: Player, itemName: String, amount: Int) {
        if (!isBroadcasting) {
            return
        }

        @Suppress("DEPRECATION")
        Bukkit.broadcastMessage(
            config.getString("buy-broadcasts.message")
                .replace(oldValue = "%player%", newValue = PlayerUtils.getSavedDisplayName(player))
                .replace(oldValue = "%item%", newValue = itemName)
                .replace(oldValue = "%amount%", newValue = amount.toString())
                .formatEco(player)
        )

        val sound = broadcastSound ?: return
        for (online in Bukkit.getOnlinePlayers()) {
            online.runOwned(plugin) { sound.playTo(online) }
        }
    }
}
