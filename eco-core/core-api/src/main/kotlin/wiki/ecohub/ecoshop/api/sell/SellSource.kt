package wiki.ecohub.ecoshop.api.sell

/** Where a sale came from. Written to logs and events. */
enum class SellSource {
    /** `/sell` and its subcommands. */
    COMMAND,
    /** The sell GUI. */
    GUI,
    /** A shop item's sell menu. */
    MENU,
    /** Another plugin, through a shop adapter or the API. */
    ADAPTER,
    /** A sell wand. */
    WAND,
    /** A sell chest. */
    CHEST
}
