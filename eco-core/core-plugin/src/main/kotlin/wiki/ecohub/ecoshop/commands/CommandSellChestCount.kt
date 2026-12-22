package wiki.ecohub.ecoshop.commands

import wiki.ecohub.ecoshop.sellchests.service.SellChestService
import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.core.command.knownPlayer
import wiki.ecohub.game.entity.player.PlayerUtils

private val setCompletions = listOf("set")

/**
 * `sellchestcount <player>` shows the count and, for an online player, their limit;
 * `sellchestcount <player> set <count>` sets the count.
 */
internal fun CommandBuilder<CommandSender>.sellChestCountCommand(chests: SellChestService) = subcommand(
    name = "sellchestcount",
    permission = "ecoshop.command.sellchestcount"
) {
    executes {
        val player = knownPlayer(0)
        val name = PlayerUtils.getSavedDisplayName(player)

        if (args.getOrNull(1).equals("set", ignoreCase = true)) {
            val count = args.getOrNull(2)?.toIntOrNull()?.takeIf { it >= 0 } ?: fail("invalid-amount")
            chests.limits.setCount(player, count)
            reply("sellchest.count-set", "player" to name, "count" to count)
        } else {
            reply(
                "sellchest.count",
                "player" to name,
                "count" to chests.limits.count(player),
                "limit" to chests.limits.limitText(player)
            )
        }
    }

    completes {
        when (args.size) {
            1 -> playerNames()
            2 -> setCompletions
            else -> emptyList()
        }
    }
}
