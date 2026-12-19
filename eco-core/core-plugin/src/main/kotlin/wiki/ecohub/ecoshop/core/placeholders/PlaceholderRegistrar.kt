package wiki.ecohub.ecoshop.core.placeholders

import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.ui.placeholder.RegistrablePlaceholder
import java.util.concurrent.CopyOnWriteArrayList

/**
 * Single owner of the plugin's entire placeholder surface. Grep here to see every
 * placeholder the plugin exposes.
 *
 * Placeholders built from config, such as one per shop item, change on reload, so
 * each [registerAll] unregisters the previous set once the new one is in place.
 */
class PlaceholderRegistrar(
    private val plugin: EcoPlugin
) {
    private val registered = CopyOnWriteArrayList<RegistrablePlaceholder>()

    fun registerAll(sources: List<PlaceholderSource>) {
        val previous = registered.toList()
        registered.clear()

        for (source in sources) {
            for (placeholder in source.externalPlaceholders(plugin)) {
                (placeholder as? RegistrablePlaceholder)?.let { registered += it.register() }
            }
        }

        previous.forEach { it.unregister() }
    }
}
