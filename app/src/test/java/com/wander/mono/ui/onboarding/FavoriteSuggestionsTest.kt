package com.wander.mono.ui.onboarding

import com.wander.mono.core.apps.AppKey
import com.wander.mono.core.apps.LaunchableApp
import org.junit.Assert.assertEquals
import org.junit.Test

class FavoriteSuggestionsTest {
    private fun app(name: String, main: Boolean = true, inPrivate: Boolean = false, activity: String = "Main") =
        LaunchableApp(
            AppKey("pkg.$name", "pkg.$name.$activity", if (main) 0L else 10L),
            name,
            isMainProfile = main,
            isPrivate = inPrivate,
        )

    private val camera = app("Camera")
    private val maps = app("Maps")
    private val notes = app("Notes")
    private val phone = app("Phone")
    private val installed = listOf(camera, maps, notes, phone)
    private val minutes = 60_000L

    private fun offered(
        apps: List<LaunchableApp> = installed,
        everyday: List<String> = emptyList(),
        favorites: List<AppKey> = emptyList(),
        todayMillis: Map<String, Long>? = null,
    ) = favoriteSuggestions(apps, everyday, favorites, todayMillis)

    @Test
    fun `without usage access the everyday apps are offered, the most common need first`() {
        assertEquals(listOf(phone, camera), offered(everyday = listOf("pkg.Phone", "pkg.Camera", "pkg.Gone")))
    }

    @Test
    fun `what was used today comes first, each app once`() {
        val today = mapOf("pkg.Notes" to 30 * minutes, "pkg.Camera" to 5 * minutes)
        assertEquals(
            listOf(notes, camera, phone),
            offered(everyday = listOf("pkg.Phone", "pkg.Camera"), todayMillis = today),
        )
    }

    @Test
    fun `a glance under a minute is no reason to offer an app`() {
        assertEquals(emptyList<LaunchableApp>(), offered(todayMillis = mapOf("pkg.Maps" to 59_000L)))
    }

    @Test
    fun `only so many are offered, and those on home always are`() {
        val many = ('A'..'Z').map { app(it.toString()) }
        val today = many.associate { it.key.packageName to 5 * minutes }
        val last = many.last()
        assertEquals(many.take(MAX_SUGGESTED) + last, offered(many, favorites = listOf(last.key), todayMillis = today))
    }

    @Test
    fun `private space apps are never offered and a work app is not the one used`() {
        val secret = app("Secret", main = false, inPrivate = true)
        val workMaps = app("Maps", main = false)
        val apps = listOf(workMaps, maps, secret)
        val today = mapOf("pkg.Maps" to 9 * minutes)
        assertEquals(listOf(maps), offered(apps, listOf("pkg.Secret"), listOf(secret.key), today))
        assertEquals(listOf(workMaps), offered(apps, favorites = listOf(workMaps.key)))
    }

    @Test
    fun `an app with two launcher entries is offered once`() {
        val contacts = app("Phone", activity = "Contacts")
        assertEquals(listOf(phone), offered(listOf(phone, contacts), everyday = listOf("pkg.Phone")))
    }
}
