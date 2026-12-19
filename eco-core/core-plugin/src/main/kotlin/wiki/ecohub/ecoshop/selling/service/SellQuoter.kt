package wiki.ecohub.ecoshop.selling.service

import wiki.ecohub.ecoshop.core.pricing.DynamicPricer
import wiki.ecohub.ecoshop.core.pricing.PriceDynamicConfig
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.item.isEmptyStack
import kotlin.math.floor

/**
 * Computes what a sell request would pay, without side effects. Prices in chunks with dynamic pricing (flat base price
 * when there is no dynamic config), stopping early if the value budget would be exceeded.
 */
class SellQuoter(
    private val pricer: DynamicPricer,
    private val resolve: (ItemStack) -> SellCandidate?,
    private val chunkSize: () -> Int
) {
    fun quote(request: SellRequest, resolveWith: ((ItemStack) -> SellCandidate?)? = null): SellQuote {
        val lookup = resolveWith ?: resolve
        val state = QuoteState(
            request = request,
            player = (request.seller as? Seller.Online)?.player,
            unsold = mutableListOf(),
            takes = LinkedHashMap(),
            candidates = HashMap()
        )

        for (index in request.target.indices) {
            val stack = request.target.get(index)

            if (stack != null && !stack.isEmptyStack) {
                planSlot(state, index, stack, lookup(stack))
            }
        }

        return SellQuote(request, priceLines(state), state.unsold.sortedBy { it.index })
    }

    private fun planSlot(state: QuoteState, index: Int, stack: ItemStack, candidate: SellCandidate?) {
        val rejection = rejection(candidate, stack, state.request, state.player)

        if (candidate == null || rejection != null) {
            state.unsold += UnsoldSlot(index, rejection ?: UnsoldReason.NOT_IN_SHOP)
        } else {
            planTake(state, index, stack, candidate)
        }
    }

    private fun planTake(state: QuoteState, index: Int, stack: ItemStack, candidate: SellCandidate) {
        val request = state.request
        val already = state.takes[candidate.id]?.sumOf { it.amount } ?: 0
        val playerLeft = if (request.bypass.playerLimits) {
            Long.MAX_VALUE
        } else {
            candidate.sellLimit.toLong() - candidate.totalSells(request.seller.owner) - already
        }
        val globalLeft = if (request.bypass.globalLimits) {
            Long.MAX_VALUE
        } else {
            candidate.globalSellLimit.toLong() - candidate.totalGlobalSells() - already
        }
        val take = minOf(stack.amount.toLong(), playerLeft, globalLeft, state.itemsLeft).coerceAtLeast(0).toInt()

        if (take < stack.amount) {
            state.unsold += UnsoldSlot(index, limitReason(playerLeft, globalLeft, state.itemsLeft))
        }

        if (take > 0) {
            state.itemsLeft -= take
            state.candidates[candidate.id] = candidate
            state.takes.getOrPut(candidate.id) { mutableListOf() } += SlotTake(index, take)
        }
    }

    private fun limitReason(playerLeft: Long, globalLeft: Long, itemsLeft: Long): UnsoldReason =
        when (minOf(a = playerLeft, b = globalLeft, c = itemsLeft)) {
            playerLeft -> UnsoldReason.PLAYER_LIMIT
            globalLeft -> UnsoldReason.GLOBAL_LIMIT
            else -> UnsoldReason.CAP_REACHED
        }

    private fun priceLines(state: QuoteState): List<QuoteLine> {
        var valueLeft = state.request.maxValue
        val lines = mutableListOf<QuoteLine>()

        for ((id, requestedTakes) in state.takes) {
            val line = priceLine(state, state.candidates.getValue(id), requestedTakes, valueLeft)

            if (line != null) {
                valueLeft -= line.economyValue ?: 0.0
                lines += line
            }
        }

        return lines
    }

    private fun priceLine(
        state: QuoteState,
        candidate: SellCandidate,
        requestedTakes: List<SlotTake>,
        valueLeft: Double
    ): QuoteLine? {
        val request = state.request
        val economy = candidate.isEconomyPrice()
        val pricing = Pricing(
            dynamic = if (request.bypass.dynamicPricing) null else candidate.sellDynamicConfig,
            base = candidate.baseSellValue(state.player),
            multiplier = request.filter.multiplierFor(candidate) * request.extraMultiplier
        )
        val priced = price(
            candidate = candidate,
            pricing = pricing,
            units = requestedTakes.sumOf { it.amount },
            valueBudget = if (economy) valueLeft else Double.MAX_VALUE
        )
        val kept = trimTakes(requestedTakes, priced.units)

        if (priced.units < requestedTakes.sumOf { it.amount }) {
            markCut(state, requestedTakes, kept)
        }

        return if (priced.units > 0) {
            QuoteLine(
                candidate = candidate,
                takes = kept,
                units = priced.units,
                baseValue = pricing.base,
                priceMultiplier = priced.multiplier,
                economyValue = if (economy) pricing.base * priced.multiplier else null
            )
        } else {
            null
        }
    }

    private fun markCut(state: QuoteState, requestedTakes: List<SlotTake>, kept: List<SlotTake>) {
        val cut = requestedTakes.firstOrNull { take ->
            kept.firstOrNull { it.index == take.index }?.amount ?: 0 < take.amount
        }

        if (cut != null && state.unsold.none { it.index == cut.index }) {
            state.unsold += UnsoldSlot(cut.index, UnsoldReason.CAP_REACHED)
        }
    }

    private fun rejection(
        candidate: SellCandidate?,
        stack: ItemStack,
        request: SellRequest,
        player: Player?
    ): UnsoldReason? = when {
        candidate == null -> UnsoldReason.NOT_IN_SHOP
        !candidate.isSellable || candidate.sellPrice == null || !candidate.matchesForSale(stack) ->
            UnsoldReason.NOT_SELLABLE
        !request.filter.allows(candidate) -> UnsoldReason.FILTERED
        else -> sellerRejection(candidate, request, player)
    }

    private fun sellerRejection(candidate: SellCandidate, request: SellRequest, player: Player?): UnsoldReason? {
        val seller = request.seller

        return when {
            seller is Seller.Offline && !seller.isEligible(candidate) -> UnsoldReason.OFFLINE_INELIGIBLE
            player != null && request.checkPermissions && !candidate.hasSellPermission(player) ->
                UnsoldReason.NO_PERMISSION
            player != null && request.checkConditions && !candidate.sellConditionsMet(player) ->
                UnsoldReason.MISSING_REQUIREMENTS
            else -> null
        }
    }

    private fun price(candidate: SellCandidate, pricing: Pricing, units: Int, valueBudget: Double): Priced {
        val size = chunkSize().coerceAtLeast(1)
        val buys = candidate.dynamicGlobalBuys()
        val startSells = candidate.dynamicGlobalSells()

        var sold = 0
        var total = 0.0
        var budget = valueBudget

        while (sold < units) {
            var n = minOf(a = size, b = units - sold)
            val factor = pricer.factor(pricing.dynamic, pricing.base, buys, startSells + sold, candidate.id)
            val unitValue = pricing.base * factor * pricing.multiplier

            if (unitValue > 0 && n * unitValue > budget) {
                n = floor(budget / unitValue).toInt().coerceAtLeast(0)
                total += n * factor * pricing.multiplier
                sold += n
                break
            }

            total += n * factor * pricing.multiplier
            budget -= n * unitValue
            sold += n
        }

        return Priced(sold, total)
    }

    private fun trimTakes(takes: List<SlotTake>, units: Int): List<SlotTake> {
        var left = units
        val result = mutableListOf<SlotTake>()
        for (take in takes) {
            if (left <= 0) break
            val amount = minOf(a = take.amount, b = left)
            result += SlotTake(take.index, amount)
            left -= amount
        }
        return result
    }

    private data class Priced(val units: Int, val multiplier: Double)

    private data class Pricing(val dynamic: PriceDynamicConfig?, val base: Double, val multiplier: Double)

    private class QuoteState(
        val request: SellRequest,
        val player: Player?,
        val unsold: MutableList<UnsoldSlot>,
        val takes: MutableMap<String, MutableList<SlotTake>>,
        val candidates: MutableMap<String, SellCandidate>
    ) {
        var itemsLeft: Long = request.maxItems.toLong()
    }
}
