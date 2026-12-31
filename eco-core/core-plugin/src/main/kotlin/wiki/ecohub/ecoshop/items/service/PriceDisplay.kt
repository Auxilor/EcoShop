package wiki.ecohub.ecoshop.items.service

import org.bukkit.entity.Player
import wiki.ecohub.core.price.ConfiguredPrice

/** The price's display for [amount] units, or empty if there is no price. */
fun ConfiguredPrice?.getDisplay(player: Player, amount: Number): String =
    this?.getDisplay(player, amount.toDouble()).orEmpty()
