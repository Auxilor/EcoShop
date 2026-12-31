package wiki.ecohub.ecoshop.sellchests.model

import wiki.ecohub.ecoshop.selling.service.CandidateSpec
import wiki.ecohub.ecoshop.selling.service.testCandidate
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class OfflineEligibilityTest {
    @Test
    fun `plain economy item is eligible`() {
        assertTrue(OfflineEligibility.isEligible(
            testCandidate("diamond", CandidateSpec(rawExpression = "10")),
            ownerAllowed = true
        ))
    }

    @Test
    fun `owner snapshot false blocks`() {
        assertFalse(OfflineEligibility.isEligible(
            testCandidate("diamond", CandidateSpec(rawExpression = "10")),
            ownerAllowed = false
        ))
    }

    @Test
    fun `non economy price blocks`() {
        assertFalse(OfflineEligibility.isEligible(
            testCandidate("d", CandidateSpec(economy = false, rawExpression = "10")),
            true
        ))
    }

    @Test
    fun `placeholder in value blocks`() {
        assertFalse(OfflineEligibility.isEligible(
            testCandidate("d", CandidateSpec(rawExpression = "10 * %player_level%")),
            true
        ))
    }

    @Test
    fun `missing expression blocks`() {
        assertFalse(OfflineEligibility.isEligible(testCandidate("d", CandidateSpec(rawExpression = null)), true))
    }

    @Test
    fun `sell conditions block`() {
        assertFalse(OfflineEligibility.isEligible(
            testCandidate("d", CandidateSpec(hasConditions = true, rawExpression = "10")),
            true
        ))
    }
}
