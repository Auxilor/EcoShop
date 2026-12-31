package wiki.ecohub.ecoshop.api.chest

import org.bukkit.Material

/** A sell chest type from `sellchests/<id>.yml`. */
interface SellChestType {
    /** The type's id: the config file name. */
    val id: String

    /** The `name`, with colour codes, or the id when it has none. */
    val displayName: String

    /** The block the chest places as: a chest, trapped chest or barrel. */
    val block: Material
}
