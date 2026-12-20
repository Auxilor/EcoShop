package wiki.ecohub.ecoshop.selling.service

import org.bukkit.Location
import org.bukkit.inventory.ItemStack

/** Quotes and commits sales. */
class SellService(
    private val quoter: SellQuoter,
    private val engine: SellEngine
) {
    /** What [request] would sell, without selling. */
    fun quote(request: SellRequest): SellQuote = quoter.quote(request)

    /** Sells what [quote] priced. */
    fun commit(quote: SellQuote, location: Location? = null): SellResult = engine.commit(quote, location)

    fun sell(
        request: SellRequest,
        location: Location? = null,
        resolveWith: ((ItemStack) -> SellCandidate?)? = null
    ): SellResult = engine.commit(quoter.quote(request, resolveWith), location)
}
