package wiki.ecohub.ecoshop.api.wand

/** A sell wand type from `sellwands/<id>.yml`. */
interface SellWand {
    /** The wand type's id: the config file name. */
    val id: String

    /** The `name`, with colour codes, or the id when it has none. */
    val displayName: String

    /** The uses a new wand has: `uses`; below 0 means unlimited. */
    val maxUses: Int

    /** What sales made with the wand are multiplied by: `multiplier`. */
    val multiplier: Double
}
