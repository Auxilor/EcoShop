package wiki.ecohub.ecoshop.commands

import wiki.ecohub.ecoshop.shops.service.Shop
import wiki.ecohub.ecoshop.shops.service.ShopService
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import wiki.ecohub.core.command.EcoCommand
import wiki.ecohub.core.command.command
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.entity.runOwned

private const val OTHERS_PERMISSION = "ecoshop.command.open.others"

/**
 * The command that opens [shop]: its menu, or its single category directly.
 * With [OTHERS_PERMISSION], the first argument opens it for that player instead.
 */
internal fun EcoPlugin.shopCommand(shop: Shop, shops: ShopService): EcoCommand =
    command(name = shop.commandName, permission = "ecoshop.open.${shop.id}") {
        executes {
            val target = if (args.isEmpty() || !sender.hasPermission(OTHERS_PERMISSION)) {
                sender as? Player ?: fail("not-player")
            } else {
                Bukkit.getPlayerExact(args[0]) ?: fail("invalid-player")
            }

            target.runOwned(plugin) {
                if (!shops.open(target, shop)) {
                    reply("invalid-shop-config", "shop" to shop.id)
                }
            }
        }

        completes {
            if (args.size != 1 || !sender.hasPermission(OTHERS_PERMISSION)) {
                emptyList()
            } else {
                playerNames()
            }
        }
    }
