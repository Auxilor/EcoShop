package wiki.ecohub.ecoshop.items.model

/** The lang.yml key of a buy or sell status, e.g. `bought-too-many`. */
val <T : Enum<T>> T.configKey: String
    get() = this.name.lowercase().replace(oldValue = "_", newValue = "-")
