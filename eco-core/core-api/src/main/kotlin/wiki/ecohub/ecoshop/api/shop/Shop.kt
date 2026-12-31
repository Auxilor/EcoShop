package wiki.ecohub.ecoshop.api.shop

/** A shop from `shops/<id>.yml`. */
interface Shop {
    /** The shop's id: the config file name. */
    val id: String

    /** The command that opens the shop: `command`. */
    val commandName: String

    /** The ids of every category placed in the shop. */
    val categoryIds: Set<String>
}
