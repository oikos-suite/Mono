package com.wander.mono.ui.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class SegmentedStripsTest {
    @Test
    fun `strips stack top down with the gap between them only`() {
        assertEquals(
            listOf(
                Strip(top = 0, height = 10, above = 0f, below = 1f),
                Strip(top = 12, height = 20, above = 1f, below = 0.5f),
                Strip(top = 34, height = 5, above = 1f, below = 0f),
            ),
            stackStrips(listOf(10, 20, 5), gap = 2, reach = 10),
        )
    }

    @Test
    fun `no rows, no strips`() {
        assertEquals(emptyList<Strip>(), stackStrips(emptyList(), gap = 2, reach = 10))
    }

    @Test
    fun `a folded row leaves no gap, and its neighbours close up as the ends of the group`() {
        val strips = stackStrips(listOf(0, 10, 0, 10, 0), gap = 2, reach = 10)
        assertEquals(listOf(0, 10, 0, 10, 0), strips.map { it.height })
        assertEquals(listOf(0, 12), listOf(strips[1].top, strips[3].top))
        assertEquals(listOf(0f, 0f), listOf(strips[1].above, strips[3].below))
    }

    @Test
    fun `a row unfolding at the end takes the round corners over little by little`() {
        assertEquals(0.4f, stackStrips(listOf(50, 4), gap = 2, reach = 10).first().below)
    }

    @Test
    fun `strips that trade height at the same total are a different layout`() {
        // The redraw depends on this: the group's size alone does not change.
        assertNotEquals(
            stackStrips(listOf(10, 20), gap = 2, reach = 10),
            stackStrips(listOf(20, 10), gap = 2, reach = 10),
        )
    }
}
