package wiki.ecohub.ecoshop.core.persistence

import org.bukkit.NamespacedKey
import wiki.ecohub.core.platform.namespacedKeyOf
import wiki.ecohub.data.PersistentDataKey
import wiki.ecohub.data.PersistentDataKeyType

/**
 * The keys EcoShop stores wand, chest and player data under; per-item counters are in
 * [ItemKeys]. Keys that take an id are made new on each call: callers create them once
 * and keep them.
 */
object ShopKeys {
    val wandId: NamespacedKey = key("sellwand_id")

    val wandUses: NamespacedKey = key("sellwand_uses")

    val wandUuid: NamespacedKey = key("sellwand_uuid")

    val wandSold: NamespacedKey = key("sellwand_sold")

    val chestType: NamespacedKey = key("sellchest_type")

    val chestOwner: NamespacedKey = key("sellchest_owner")

    val chestSold: NamespacedKey = key("sellchest_sold")

    /** The lookup id of a config-defined custom item, e.g. `sellwand_<id>`. */
    fun customItem(name: String): NamespacedKey = key(name)

    fun chestCount() = intKey("sellchest_count")

    fun offlineAllowed() = PersistentDataKey(key("sellchest_offline_allowed"), PersistentDataKeyType.BOOLEAN, false)

    fun offlineMoney() = PersistentDataKey(key("sellchest_offline_money"), PersistentDataKeyType.DOUBLE, 0.0)

    fun offlineUnits() = intKey("sellchest_offline_units")

    fun wandPeriodUses(wandId: String) = intKey("sellwand_${wandId}_period_uses")

    fun wandPeriodStart(wandId: String) = intKey("sellwand_${wandId}_period_start")

    internal fun intKey(name: String) = PersistentDataKey(key(name), PersistentDataKeyType.INT, 0)

    internal fun key(name: String): NamespacedKey = namespacedKeyOf(namespace = "ecoshop", key = name)
}
