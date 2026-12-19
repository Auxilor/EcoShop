package wiki.ecohub.ecoshop.selling.service

import wiki.ecohub.ecoshop.fakeStack
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class SellTargetTest {
    @Test
    fun `list target removes amounts`() {
        val a = fakeStack(10)
        val b = fakeStack(3)
        val target = ListTarget(listOf(a, b))

        assertEquals(listOf(0, 1), target.indices)
        target.remove(index = 0, amount = 4)
        target.remove(index = 1, amount = 3)

        assertEquals(6, a.amount)
        assertEquals(0, b.amount)
    }
}
