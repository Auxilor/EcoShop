package com.willfp.ecoshop.api.sell

/** Where a sale came from. Written to logs and events. */
enum class SellSource {
    COMMAND,
    GUI,
    MENU,
    ADAPTER,
    WAND,
    CHEST
}
