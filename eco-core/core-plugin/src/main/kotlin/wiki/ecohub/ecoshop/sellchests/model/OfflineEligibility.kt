package wiki.ecohub.ecoshop.sellchests.model

import wiki.ecohub.ecoshop.selling.service.SellCandidate

/** Which shop items a sell chest may sell while its owner is offline. */
object OfflineEligibility {
    fun isEligible(candidate: SellCandidate, ownerAllowed: Boolean): Boolean {
        val fixedPrice = candidate.isEconomyPrice() && candidate.rawSellValueExpression?.let { '%' !in it } == true
        return ownerAllowed && fixedPrice && !candidate.hasSellConditions
    }
}
