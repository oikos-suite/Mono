package com.wander.mono.ui.drawer

import com.wander.mono.core.apps.PrivateSpaceState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchPrivateTest {
    private val present = PrivateSpaceState.Present(locked = true, canOpenSettings = false)

    @Test
    fun `a few letters find the private space that shows in the drawer`() {
        assertNull(privateSpaceHit("pr", NAME, present))
        val hit = privateSpaceHit("priv", NAME, present)
        assertEquals(NAME, hit?.label)
        assertEquals(true, hit?.locked)
    }

    @Test
    fun `one that hides itself answers to its whole name only`() {
        assertNull(privateSpaceHit("private", NAME, PrivateSpaceState.Hidden))
        assertTrue(privateSpaceHit("private space", NAME, PrivateSpaceState.Hidden)!!.hidden)
    }

    @Test
    fun `nothing to find on a phone without one, or under another name`() {
        assertNull(privateSpaceHit("private space", NAME, PrivateSpaceState.Absent))
        assertNull(privateSpaceHit("maps", NAME, present))
    }

    private companion object {
        const val NAME = "Private space"
    }
}
