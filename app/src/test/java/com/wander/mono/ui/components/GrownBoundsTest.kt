package com.wander.mono.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GrownBoundsTest {
    private val window = Size(1000f, 2000f)
    private val row = Rect(40f, 600f, 960f, 780f)

    @Test
    fun `a surface starts as large as what opened it and ends as large as its window`() {
        assertEquals(row, grownBounds(row, window, grown = 0f))
        assertEquals(Rect(Offset.Zero, window), grownBounds(row, window, grown = 1f))
    }

    @Test
    fun `every edge moves out from there, none ahead of the others`() {
        assertEquals(Rect(20f, 300f, 980f, 1390f), grownBounds(row, window, grown = 0.5f))
    }

    @Test
    fun `out of nothing known, it opens from the middle of the window`() {
        val start = grownBounds(origin = null, window, grown = 0f)
        assertEquals(500f, start.center.x, 0.5f)
        assertEquals(1000f, start.center.y, 0.5f)
        assertTrue(start.height < start.width)
        assertEquals(Rect(Offset.Zero, window), grownBounds(origin = null, window, grown = 1f))
    }
}
