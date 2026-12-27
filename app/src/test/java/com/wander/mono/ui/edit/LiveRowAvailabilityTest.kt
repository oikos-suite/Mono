package com.wander.mono.ui.edit

import com.wander.mono.core.apps.AppKey
import com.wander.mono.core.apps.LaunchableApp
import com.wander.mono.core.notifications.LiveActivity
import com.wander.mono.core.notifications.LiveActivityKind
import com.wander.mono.core.notifications.NotificationPreview
import com.wander.mono.core.notifications.PackageUser
import com.wander.mono.core.notifications.PreviewExpansion
import com.wander.mono.core.notifications.Redaction
import com.wander.mono.data.LiveRowKind
import org.junit.Assert.assertEquals
import org.junit.Test

class LiveRowAvailabilityTest {
    private val signal = app("org.signal", "Signal")
    private val workSignal = app("org.signal", "Signal", serial = 10, main = false)
    private val etar = app("at.bitfire.etar", "Calendar")

    private fun app(pkg: String, label: String, serial: Long = 0, main: Boolean = true) =
        LaunchableApp(AppKey(pkg, "$pkg.Main", serial), label, main)

    private fun preview(owner: PackageUser) = NotificationPreview(
        key = owner.packageName,
        owner = owner,
        title = null,
        text = "Hi",
        redaction = Redaction.Full,
        contentIntent = null,
        autoCancel = true,
        isClearable = true,
        reply = null,
        expansion = PreviewExpansion(emptyList(), emptyList(), emptyList()),
    )

    @Test
    fun `a preview switch belongs to the favourite in the notification's profile`() {
        val owner = PackageUser("org.signal", 10)
        val available = previewAvailability(mapOf(owner to preview(owner)), listOf(signal, workSignal, etar))
        assertEquals(mapOf(workSignal.key to setOf(LiveRowKind.NotificationPreview)), available)
    }

    @Test
    fun `live activity switches belong to the favourite in the notification's profile, one per kind`() {
        fun live(owner: PackageUser, kind: LiveActivityKind) = LiveActivity(
            key = "$owner:$kind",
            owner = owner,
            kind = kind,
            title = "Title",
            text = null,
            progress = null,
            chronometer = null,
            icon = null,
            actions = emptyList(),
            contentIntent = null,
        )
        val work = PackageUser("org.signal", 10)
        val available = liveActivityAvailability(
            listOf(live(work, LiveActivityKind.Progress), live(work, LiveActivityKind.Timer)),
            listOf(signal, workSignal, etar),
        )
        assertEquals(mapOf(workSignal.key to setOf(LiveRowKind.LiveUpdate, LiveRowKind.Timer)), available)
    }

    @Test
    fun `availability merges per app`() {
        val merged = mergeAvailability(
            mapOf(signal.key to setOf(LiveRowKind.Timer)),
            mapOf(signal.key to setOf(LiveRowKind.NotificationPreview), etar.key to setOf(LiveRowKind.Navigation)),
        )
        assertEquals(
            mapOf(
                signal.key to setOf(LiveRowKind.Timer, LiveRowKind.NotificationPreview),
                etar.key to setOf(LiveRowKind.Navigation),
            ),
            merged,
        )
    }
}
