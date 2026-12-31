package wiki.ecohub.ecoshop.selling.service

import wiki.ecohub.ecoshop.api.event.EcoShopContainerSellEvent
import wiki.ecohub.ecoshop.api.sell.ContainerSaleLine
import wiki.ecohub.ecoshop.api.sell.SellSource
import org.bukkit.Location
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import org.bukkit.event.Event

data class SellLogEntry(
    val playerName: String,
    val itemId: String,
    val units: Int,
    val value: Double,
    val source: SellSource
)

/** Applies a quote: pays, removes items, records sells, fires events and effects, logs. */
class SellEngine(
    private val callEvent: (Event) -> Unit,
    private val payOffline: (OfflinePlayer, Double) -> Boolean,
    private val log: (SellLogEntry) -> Unit
) {
    fun commit(quote: SellQuote, location: Location? = null): SellResult =
        if (quote.isEmpty || containerSaleCancelled(quote, location)) {
            SellResult(emptyList(), emptyList(), quote.unsold)
        } else {
            pay(quote)
        }

    private fun containerSaleCancelled(quote: SellQuote, location: Location?): Boolean {
        val request = quote.request
        val seller = request.seller

        if (location == null || request.source !in CONTAINER_SOURCES) {
            return false
        }

        val event = EcoShopContainerSellEvent(
            seller.owner,
            (seller as? Seller.Online)?.player,
            request.source,
            location,
            quote.lines.map { ContainerSaleLine(it.candidate, it.units, it.baseValue * it.priceMultiplier) }
        )
        callEvent(event)
        return event.isCancelled
    }

    private fun pay(quote: SellQuote): SellResult {
        val request = quote.request
        val paid = mutableListOf<PaidLine>()
        val failed = mutableListOf<QuoteLine>()

        for (line in quote.lines) {
            val paidLine = if (isIntact(request, line)) payLine(request, line) else null

            if (paidLine == null) {
                failed += line
            } else {
                complete(request, line, paidLine)
                paid += paidLine
            }
        }

        return SellResult(paid, failed, quote.unsold)
    }

    private fun isIntact(request: SellRequest, line: QuoteLine): Boolean = line.takes.all { take ->
        val stack = request.target.get(take.index)
        stack != null && stack.amount >= take.amount && line.candidate.matchesForSale(stack)
    }

    private fun payLine(request: SellRequest, line: QuoteLine): PaidLine? = when (val seller = request.seller) {
        is Seller.Online -> {
            payOnline(request, line, seller.player)
        }

        is Seller.Offline -> {
            line.economyValue
                ?.takeIf { payOffline(seller.owner, it) }
                ?.let { value ->
                    PaidLine(
                        candidate = line.candidate,
                        units = line.units,
                        multiplier = line.priceMultiplier,
                        economyValue = value,
                        value = value
                    )
                }
        }
    }

    private fun payOnline(request: SellRequest, line: QuoteLine, player: Player): PaidLine {
        val candidate = line.candidate
        val first = checkNotNull(request.target.get(line.takes.first().index)) { "Sold slot is empty" }
        val eventMultiplier = candidate.fireSellEvent(player, first, line.units, request.source)
        val applied = if (request.applyEventMultiplier) eventMultiplier else 1.0
        val multiplier = line.priceMultiplier * applied
        candidate.giveSellPayout(player, multiplier)

        return PaidLine(
            candidate = candidate,
            units = line.units,
            multiplier = multiplier,
            economyValue = line.economyValue?.times(applied),
            value = line.baseValue * multiplier
        )
    }

    private fun complete(request: SellRequest, line: QuoteLine, paidLine: PaidLine) {
        val seller = request.seller
        val candidate = line.candidate

        for (take in line.takes) {
            request.target.remove(index = take.index, amount = take.amount)
        }

        candidate.recordSell(seller.owner, line.units, request.bypass)

        if (seller is Seller.Online) {
            candidate.triggerSellEffects(seller.player, line.units)
        }

        log(
            SellLogEntry(
                playerName = seller.owner.name ?: seller.owner.uniqueId.toString(),
                itemId = candidate.id,
                units = line.units,
                value = paidLine.value,
                source = request.source
            )
        )
    }

    private companion object {
        val CONTAINER_SOURCES = setOf(SellSource.WAND, SellSource.CHEST)
    }
}
