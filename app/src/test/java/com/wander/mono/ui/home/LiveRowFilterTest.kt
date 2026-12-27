package com.wander.mono.ui.home

import com.wander.mono.core.apps.AppKey
import com.wander.mono.core.notifications.NotificationPreview
import com.wander.mono.core.notifications.PackageUser
import com.wander.mono.core.notifications.PreviewExpansion
import com.wander.mono.core.notifications.Redaction
import com.wander.mono.data.LiveRowKind
import com.wander.mono.data.LiveRowRef
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class LiveRowFilterTest {
    private val signal = AppKey("org.signal", "org.signal.Main", 0)
    private val workSignal = AppKey("org.signal", "org.signal.Main", 10)

    private fun preview(owner: PackageUser) = NotificationPreview(
        key = "0|${owner.packageName}|${owner.userSerial}",
        owner = owner,
        title = "Léa",
        text = "Hi",
        redaction = Redaction.Full,
        contentIntent = null,
        autoCancel = true,
        isClearable = true,
        reply = null,
        expansion = PreviewExpansion(emptyList(), emptyList(), emptyList()),
    )

    private val previews = listOf(PackageUser("org.signal", 0), PackageUser("org.signal", 10))
        .associateWith(::preview)

    @Test
    fun `a preview switched off hides only in that profile`() {
        val off = setOf(LiveRowRef(workSignal, LiveRowKind.NotificationPreview))
        assertEquals(setOf(PackageUser("org.signal", 0)), previews.unlessHidden(off).keys)
    }

    @Test
    fun `previews stay when nothing of their kind is off`() {
        assertSame(previews, previews.unlessHidden(setOf(LiveRowRef(signal, LiveRowKind.Timer))))
    }
}
