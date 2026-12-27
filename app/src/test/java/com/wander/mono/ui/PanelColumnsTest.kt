package com.wander.mono.ui

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Test

class PanelColumnsTest {
    @Test
    fun `apps go in as many columns as fit, and always in one`() {
        assertEquals(1, panelColumns(200.dp))
        assertEquals(1, panelColumns(495.dp))
        assertEquals(2, panelColumns(696.dp))
        assertEquals(3, panelColumns(944.dp))
    }
}
