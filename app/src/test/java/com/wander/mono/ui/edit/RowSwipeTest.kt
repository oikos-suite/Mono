package com.wander.mono.ui.edit

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RowSwipeTest {
    private val measures = RowSwipeMeasures(72f, flick = 600f, flickDistance = 24f, give = 260f, refuse = 20f)

    private fun side(dragged: Float, velocity: Float = 0f) = swipeSideFor(dragged, velocity, measures)

    @Test
    fun `past the distance, letting go counts on the side it was pulled to`() {
        assertEquals(SwipeSide.Right, side(80f))
        assertEquals(SwipeSide.Left, side(-80f))
        assertNull(side(60f))
    }

    @Test
    fun `a flick counts sooner, but not from a mere touch`() {
        assertEquals(SwipeSide.Left, side(-30f, velocity = -900f))
        assertNull(side(-10f, velocity = -900f))
    }

    @Test
    fun `flicked back to its place it does nothing, however far it went`() {
        assertNull(side(200f, velocity = -900f))
        assertNull(side(-200f, velocity = 900f))
    }
}
