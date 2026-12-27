package com.wander.mono.ui.bar

import org.junit.Assert.assertEquals
import org.junit.Test

class BarFrameTest {
    private val rest = BarPose(live = 1f, drawer = 0f, expanded = 0f, field = 0f, alone = 0f)

    private fun frame(pose: BarPose) = barFrame(WIDTH, HEIGHT, GAP, pose)

    @Test
    fun `at rest the field is a round button beside the live part`() {
        assertEquals(BarFrame(liveWidth = 332, liveLift = 0, fieldWidth = HEIGHT), frame(rest))
    }

    @Test
    fun `with nothing live the field is the whole bar`() {
        assertEquals(WIDTH, frame(rest.copy(live = 0f)).fieldWidth)
        assertEquals(WIDTH, frame(rest.copy(live = 0f, drawer = 1f)).fieldWidth)
    }

    @Test
    fun `over the drawer the live part keeps only its picture`() {
        assertEquals(BarFrame(liveWidth = HEIGHT, liveLift = 0, fieldWidth = 332), frame(rest.copy(drawer = 1f)))
    }

    @Test
    fun `open, the live part rises over the field, both as wide as the bar`() {
        val open = frame(rest.copy(expanded = 1f))
        assertEquals(BarFrame(liveWidth = WIDTH, liveLift = HEIGHT + GAP, fieldWidth = WIDTH), open)
    }

    @Test
    fun `searching or replying takes the whole bar`() {
        assertEquals(WIDTH, frame(rest.copy(field = 1f)).fieldWidth)
    }

    @Test
    fun `on its own the live part reaches the bar's end, with no gap left over`() {
        assertEquals(BarFrame(liveWidth = WIDTH, liveLift = 0, fieldWidth = 0), frame(rest.copy(alone = 1f)))
    }

    @Test
    fun `a spring past its end never makes a part wider than the bar`() {
        val past = frame(rest.copy(expanded = 1.1f, field = 1.1f))
        assertEquals(WIDTH, past.liveWidth)
        assertEquals(WIDTH, past.fieldWidth)
    }

    private companion object {
        const val WIDTH = 400
        const val HEIGHT = 64
        const val GAP = 4
    }
}
