package com.wander.mono.ui.settings

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ChoiceRowWidthsTest {
    private val even = listOf(1f, 1f, 1f)

    @Test
    fun `each label keeps its own width plus its share of what is left`() {
        assertEquals(listOf(33, 43, 24), rowWidths(listOf(20, 30, 10), even, width = 104, gap = 2))
    }

    @Test
    fun `the chosen one takes more of what is left`() {
        assertEquals(listOf(30, 20, 20), rowWidths(listOf(10, 10, 10), listOf(2f, 1f, 1f), width = 74, gap = 2))
    }

    @Test
    fun `labels that do not fit at full width wrap instead of shrinking`() {
        assertNull(rowWidths(listOf(60, 60), listOf(1f, 1f), width = 100, gap = 2))
    }
}
