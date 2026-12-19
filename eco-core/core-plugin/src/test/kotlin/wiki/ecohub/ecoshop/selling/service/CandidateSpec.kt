package wiki.ecohub.ecoshop.selling.service

import wiki.ecohub.ecoshop.core.pricing.PriceDynamicConfig
import io.mockk.every
import io.mockk.mockk
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.price.ConfiguredPrice

/** The values a mocked SellCandidate returns. */
data class CandidateSpec(
    val base: Double = 10.0,
    val sellLimit: Int = Int.MAX_VALUE,
    val globalSellLimit: Int = Int.MAX_VALUE,
    val playerSells: Int = 0,
    val globalSells: Int = 0,
    val dynamicSells: Int = 0,
    val dynamic: PriceDynamicConfig? = null,
    val economy: Boolean = true,
    val permitted: Boolean = true,
    val conditionsMet: Boolean = true,
    val hasConditions: Boolean = false,
    val rawExpression: String? = base.toString(),
    val matches: (ItemStack) -> Boolean = { true }
)

/** Builds a mocked SellCandidate with sensible defaults. */
fun testCandidate(candidateId: String, spec: CandidateSpec = CandidateSpec()): SellCandidate = mockk(relaxed = true) {
    every { id } returns candidateId
    every { categoryIds } returns emptySet()
    every { sellPrice } returns mockk<ConfiguredPrice>(relaxed = true)
    every { isSellable } returns true
    every { sellLimit } returns spec.sellLimit
    every { globalSellLimit } returns spec.globalSellLimit
    every { totalSells(any()) } returns spec.playerSells
    every { totalGlobalSells() } returns spec.globalSells
    every { dynamicGlobalBuys() } returns 0
    every { dynamicGlobalSells() } returns spec.dynamicSells
    every { sellDynamicConfig } returns spec.dynamic
    every { isEconomyPrice() } returns spec.economy
    every { hasSellPermission(any()) } returns spec.permitted
    every { sellConditionsMet(any()) } returns spec.conditionsMet
    every { hasSellConditions } returns spec.hasConditions
    every { rawSellValueExpression } returns spec.rawExpression
    every { baseSellValue(any()) } returns spec.base
    every { baseSellValue(null) } returns spec.base
    every { matchesForSale(any()) } answers { spec.matches(firstArg()) }
}
