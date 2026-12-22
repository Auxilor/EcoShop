package wiki.ecohub.ecoshop.items.service

import org.bukkit.OfflinePlayer
import wiki.ecohub.ecoshop.core.persistence.ItemKeys
import wiki.ecohub.ecoshop.selling.model.SellBypass
import wiki.ecohub.ecoshop.selling.service.SellCounters

/** Every counter of the shop item with [id], updated together. */
class ItemCounters(id: String) : SellCounters {
    private val counterLock = Any()

    /** The server-wide counters dynamic pricing reads. */
    val dynamicState = DynamicPricingState(id)

    /** How many times each player, and the server, has bought this item. */
    val bought = ItemCounter(key = ItemKeys.timesBought(id), lock = counterLock)

    /** How many times each player, and the server, has sold this item. */
    val sold = ItemCounter(key = ItemKeys.timesSold(id), lock = counterLock)

    override fun totalSells(player: OfflinePlayer): Int = sold.total(player)

    override fun totalGlobalSells(): Int = sold.global()

    override fun dynamicGlobalBuys(): Int = dynamicState.globalBuys()

    override fun dynamicGlobalSells(): Int = dynamicState.globalSells()

    /** Adds [amount] to the player, global and dynamic buy counters together. */
    fun recordBuy(player: OfflinePlayer, amount: Int) {
        synchronized(counterLock) {
            bought.addPlayer(player, amount)
            bought.addGlobal(amount)
            dynamicState.addBuys(amount)
        }
    }

    override fun recordSell(player: OfflinePlayer, amount: Int, bypass: SellBypass) {
        if (amount <= 0) {
            return
        }

        synchronized(counterLock) {
            if (!bypass.playerLimits) {
                sold.addPlayer(player, amount)
            }
            if (!bypass.globalLimits) {
                sold.addGlobal(amount)
            }
            if (!bypass.dynamicPricing) {
                dynamicState.addSells(amount)
            }
        }
    }
}
