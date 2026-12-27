package com.wander.mono.ui.home

import com.wander.mono.core.apps.AppKey
import com.wander.mono.core.apps.LaunchableApp
import com.wander.mono.core.notifications.NotificationPreview
import com.wander.mono.core.notifications.PackageUser
import com.wander.mono.core.notifications.PreviewExpansion
import com.wander.mono.core.notifications.Redaction
import com.wander.mono.ui.components.AppBadge
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test

class AppPreviewTest {
    private val phalanx = app("org.phalanx.android", "Phalanx")
    private val clock = app("com.android.deskclock", "Clock")
    private val workPhalanx = app("org.phalanx.android", "Phalanx", serial = 10)

    private fun app(pkg: String, label: String, serial: Long = 0) =
        LaunchableApp(AppKey(pkg, "$pkg.Main", serial), label, serial == 0L)

    private fun preview(owner: PackageUser, text: String) = NotificationPreview(
        key = "0|${owner.packageName}|$text",
        owner = owner,
        title = "Léa",
        text = text,
        redaction = Redaction.Full,
        contentIntent = null,
        autoCancel = true,
        isClearable = true,
        reply = null,
        expansion = PreviewExpansion(emptyList(), emptyList(), emptyList()),
    )

    private fun owner(app: LaunchableApp) = PackageUser(app.key.packageName, app.key.userSerial)

    private fun words(rows: List<HomeRow>) = rows.map { (it as? HomeRow.App)?.preview?.text }

    @Test
    fun `an app's messages are part of its own row, per profile`() {
        val rows = listOf(phalanx, clock, workPhalanx).map { HomeRow.App(it, AppBadge.None) }
        val previews = mapOf(owner(workPhalanx) to preview(owner(workPhalanx), "work"))
        assertEquals(listOf(null, null, "work"), words(withPreviews(rows, previews)))
    }

    @Test
    fun `previews of apps that are not favourites are not shown`() {
        val rows = listOf(HomeRow.App(clock, AppBadge.None))
        assertSame(rows, withPreviews(rows, emptyMap()))
        assertEquals(rows, withPreviews(rows, mapOf(owner(phalanx) to preview(owner(phalanx), "x"))))
    }

    @Test
    fun `messages are keyed by their app, so newer ones update them in place`() {
        val first = AppPreview(phalanx, preview(owner(phalanx), "one"))
        val second = AppPreview(phalanx, preview(owner(phalanx), "two"))
        assertEquals(first.key, second.key)
    }

    @Test
    fun `messages are found by their key, in a folder too, until they are gone`() {
        val waiting = HomeRow.App(phalanx, AppBadge.Dot, preview(owner(phalanx), "hi"))
        val folder = HomeRow.Folder("f", "Friends", listOf(waiting), AppBadge.Dot)
        val key = waiting.messages?.key
        assertEquals(waiting.messages, messagesFor(listOf(folder), key))
        assertNull(messagesFor(listOf(HomeRow.App(phalanx, AppBadge.None)), key))
        assertNull(messagesFor(listOf(folder), null))
    }
}
