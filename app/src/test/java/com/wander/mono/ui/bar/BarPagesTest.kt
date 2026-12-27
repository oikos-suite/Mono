package com.wander.mono.ui.bar

import com.wander.mono.core.apps.AppKey
import com.wander.mono.core.apps.LaunchableApp
import com.wander.mono.core.media.PlayingMedia
import com.wander.mono.core.notifications.LiveActivity
import com.wander.mono.core.notifications.LiveActivityKind
import com.wander.mono.core.notifications.PackageUser
import com.wander.mono.data.Focus
import com.wander.mono.ui.bar.media.HomePlayer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BarPagesTest {
    private val maps = LaunchableApp(AppKey("app.organicmaps", "Main", 0), "Maps", true)
    private val catalog = listOf(maps)
    private val player = HomePlayer(
        PlayingMedia(
            packageName = "org.wanda",
            title = "Title",
            artist = null,
            art = null,
            artColor = null,
            isPlaying = true,
            canSkipNext = true,
            canSkipPrevious = true,
            canSeek = true,
            progress = null,
            upNext = emptyList(),
            output = null,
            pausedAtMs = null,
        ),
        app = null,
    )
    private val route = activity("app.organicmaps", LiveActivityKind.Navigation)
    private val timer = activity("com.clock", LiveActivityKind.Timer)
    private val download = activity("org.browser", LiveActivityKind.Progress)

    private fun activity(pkg: String, kind: LiveActivityKind) = LiveActivity(
        key = "$pkg:$kind",
        owner = PackageUser(pkg, 0),
        kind = kind,
        title = "Title",
        text = null,
        progress = null,
        chronometer = null,
        icon = null,
        actions = emptyList(),
        contentIntent = null,
    )

    private fun live(activity: LiveActivity, app: LaunchableApp? = null) = BarPage.Live(activity, app)

    @Test
    fun `nothing going on leaves the bar to the search`() {
        assertEquals(emptyList<BarPage>(), barPages(null, null, null, emptyList(), catalog))
    }

    @Test
    fun `pages go from what the user is doing to what runs on its own`() {
        val focus = Focus(maps.key, until = 5_000)
        assertEquals(
            listOf(
                BarPage.Focused(maps, 5_000),
                live(route, maps),
                live(timer),
                BarPage.Music(player),
                live(download),
            ),
            barPages(null, focus, player, listOf(download, timer, route), catalog),
        )
    }

    @Test
    fun `quiet mode leads and leaves out a progress`() {
        assertEquals(
            listOf(BarPage.Quiet(0), live(timer), BarPage.Music(player)),
            barPages(0, null, player, listOf(download, timer), catalog),
        )
    }

    @Test
    fun `a focus on an app that is gone has no page`() {
        val gone = Focus(AppKey("gone.app", "Main", 0), until = 5_000)
        assertEquals(emptyList<BarPage>(), barPages(null, gone, null, emptyList(), catalog))
    }

    @Test
    fun `what just started takes the bar, a progress only an empty one`() {
        val music = BarPage.Music(player)
        assertEquals(live(timer).key, pageAfter(music.key, listOf(music), listOf(live(timer), music)))
        assertEquals(music.key, pageAfter(music.key, listOf(music), listOf(music, live(download))))
        assertEquals(live(download).key, pageAfter(null, emptyList(), listOf(live(download))))
    }

    @Test
    fun `the page shown stays until it ends`() {
        val pages = listOf(live(timer), BarPage.Music(player))
        assertEquals("music", pageAfter("music", pages, pages))
        assertEquals(live(timer).key, pageAfter("music", pages, listOf(live(timer))))
        assertNull(pageAfter("music", pages, emptyList()))
    }

    @Test
    fun `only what has more to show pulls open`() {
        assertTrue(BarPage.Music(player).expands)
        assertTrue(live(timer).expands)
        assertFalse(BarPage.Quiet(0).expands)
        assertFalse(BarPage.Focused(maps, 5_000).expands)
    }
}
