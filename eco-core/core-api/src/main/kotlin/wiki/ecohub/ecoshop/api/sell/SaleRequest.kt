package wiki.ecohub.ecoshop.api.sell

import org.bukkit.entity.Player

/** What to quote: which stacks, who sells them, and which checks apply. */
data class SaleRequest(
    /** The player paid for the sale. Null quotes prices only: a quote without a player cannot be sold. */
    val player: Player?,
    /** What the sale is logged and evented as. */
    val source: SellSource,
    /** The stacks to sell from. */
    val stacks: SaleStacks,
    /** The most items to sell. */
    val maxItems: Int = Int.MAX_VALUE,
    /** A multiplier on top of the shop's own, such as a booster from the calling plugin. */
    val multiplier: Double = 1.0,
    /**
     * If true, permissions, sell conditions and sell limits are not checked, and a sale does not
     * count towards the limits.
     */
    val priceOnly: Boolean = false
)
