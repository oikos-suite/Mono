package com.wander.mono.ui.bar

import com.wander.mono.core.apps.AppKey
import com.wander.mono.core.apps.LaunchableApp
import com.wander.mono.core.notifications.LiveActivity
import com.wander.mono.core.notifications.LiveActivityKind
import com.wander.mono.core.notifications.PackageUser
import com.wander.mono.data.LiveRowKind
import com.wander.mono.data.LiveRowRef
import org.junit.Assert.assertEquals
import org.junit.Test

class LiveActivitiesShownTest {
    private val clock = app("com.android.deskclock", "Clock")
    private val maps = app("app.organicmaps", "Maps")
    private val workClock = app("com.android.deskclock", "Clock", serial = 10)

    private fun app(pkg: String, label: String, serial: Long = 0) =
        LaunchableApp(AppKey(pkg, "$pkg.Main", serial), label, serial == 0L)

    private fun activity(app: LaunchableApp, kind: LiveActivityKind) = LiveActivity(
        key = "${app.key.packageName}:$kind",
        owner = PackageUser(app.key.packageName, app.key.userSerial),
        kind = kind,
        title = "Title",
        text = null,
        progress = null,
        chronometer = null,
        icon = null,
        actions = emptyList(),
        contentIntent = null,
    )

    @Test
    fun `a kind off in settings or switched off for that app is not shown`() {
        val timer = activity(clock, LiveActivityKind.Timer)
        val workTimer = activity(workClock, LiveActivityKind.Timer)
        val route = activity(maps, LiveActivityKind.Navigation)
        val all = listOf(timer, workTimer, route)
        val everyKind = LiveActivityKind.entries.toSet()
        assertEquals(listOf(timer, workTimer), liveActivitiesShown(all, emptySet(), setOf(LiveActivityKind.Timer)))
        val off = setOf(
            LiveRowRef(workClock.key, LiveRowKind.Timer),
            LiveRowRef(maps.key, LiveRowKind.NotificationPreview),
        )
        assertEquals(listOf(timer, route), liveActivitiesShown(all, off, everyKind))
    }
}
