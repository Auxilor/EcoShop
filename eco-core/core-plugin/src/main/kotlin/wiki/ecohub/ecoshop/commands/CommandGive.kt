package wiki.ecohub.ecoshop.commands

import wiki.ecohub.ecoshop.sellchests.service.SellChestService
import wiki.ecohub.ecoshop.sellwands.service.SellWandService
import org.bukkit.Bukkit
import org.bukkit.command.CommandSender
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.core.command.CommandContext
import wiki.ecohub.game.entity.player.giveOrDrop
import wiki.ecohub.game.entity.runOwned

private const val AMOUNT_ARGS = 3

internal fun CommandBuilder<CommandSender>.giveWandCommand(wands: SellWandService) = subcommand(
    name = "givewand",
    permission = "ecoshop.command.givewand"
) {
    executes {
        val player = Bukkit.getPlayer(argument(0, "must-specify-player")) ?: fail("invalid-player")
        val wand = wands.find(args.getOrNull(1)) ?: fail("sellwand.invalid-wand")
        val amount = giveAmount()

        player.runOwned(plugin) {
            player.giveOrDrop(List(amount) { wands.items.create(wand) })

            reply("sellwand.given", "amount" to amount, "wand" to wand.displayName, "player" to player.name)
        }
    }

    completes {
        giveCompletions { wands.all().map { it.id } }
    }
}

internal fun CommandBuilder<CommandSender>.giveSellChestCommand(chests: SellChestService) = subcommand(
    name = "givesellchest",
    permission = "ecoshop.command.givesellchest"
) {
    executes {
        val player = Bukkit.getPlayer(argument(0, "must-specify-player")) ?: fail("invalid-player")
        val type = chests.find(args.getOrNull(1)) ?: fail("sellchest.invalid-type")
        val amount = giveAmount()

        player.runOwned(plugin) {
            player.giveOrDrop(stacksOf(amount) { chests.items.create(type) })

            reply("sellchest.given", "amount" to amount, "type" to type.displayName, "player" to player.name)
        }
    }

    completes {
        giveCompletions { chests.all().map { it.id } }
    }
}

private fun CommandContext<CommandSender>.giveAmount(): Int =
    args.getOrNull(2)?.toIntOrNull()?.coerceAtLeast(1) ?: 1

private fun CommandContext<CommandSender>.giveCompletions(ids: () -> List<String>): List<String> =
    when (args.size) {
        1 -> playerNames()
        2 -> ids()
        AMOUNT_ARGS -> giveAmountCompletions
        else -> emptyList()
    }

private fun stacksOf(amount: Int, create: () -> ItemStack): List<ItemStack> {
    val stacks = mutableListOf<ItemStack>()
    var left = amount

    while (left > 0) {
        val stack = create()
        stack.amount = left.coerceAtMost(stack.maxStackSize)
        left -= stack.amount
        stacks += stack
    }

    return stacks
}
