package wiki.ecohub.ecoshop.commands

import wiki.ecohub.ecoshop.shops.service.ShopService
import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder

internal fun CommandBuilder<CommandSender>.rotateCommand(shops: ShopService) = subcommand(
    name = "rotate",
    permission = "ecoshop.command.rotate"
) {
    executes {
        val id = argument(0, "must-specify-category")
        val scheduler = shops.categories.find(id)?.scheduler

        if (scheduler == null) {
            reply("invalid-category", "category" to id)
        } else {
            scheduler.forceRotate()
            reply("rotate-success", "category" to id)
        }
    }

    completes {
        if (args.size == 1) {
            shops.categories.all().filter { it.scheduler != null }.map { it.id }
        } else {
            emptyList()
        }
    }
}
