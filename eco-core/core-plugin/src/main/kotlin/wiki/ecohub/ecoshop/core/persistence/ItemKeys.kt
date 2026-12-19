package wiki.ecohub.ecoshop.core.persistence

import wiki.ecohub.data.PersistentDataKey
import wiki.ecohub.data.PersistentDataKeyType

/** The keys each shop item's buy, sell and dynamic pricing counters are stored under. */
object ItemKeys {
    fun timesBought(itemId: String) = ShopKeys.intKey("${itemId}_times_bought")

    fun timesSold(itemId: String) = ShopKeys.intKey("${itemId}_times_sold")

    fun dynamicBuys(itemId: String) = ShopKeys.intKey("${itemId}_dp_buys")

    fun dynamicSells(itemId: String) = ShopKeys.intKey("${itemId}_dp_sells")

    fun legacyLastDecay(itemId: String) = ShopKeys.intKey("${itemId}_dp_last_decay")

    fun lastDecayTime(itemId: String) =
        PersistentDataKey(ShopKeys.key("${itemId}_dp_last_decay_time"), PersistentDataKeyType.DOUBLE, 0.0)
}
