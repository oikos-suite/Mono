package com.wander.mono.ui.onboarding

import com.wander.mono.core.apps.AppKey
import com.wander.mono.core.apps.LaunchableApp

/**
 * The few apps the favourites step offers, from all of [apps]: with today's foreground time by package
 * ([todayMillis], null without usage access) those used for at least [MIN_USE_MS], most used first, then
 * the ones this phone uses for everyday needs ([everyday], in order), then what is on home already
 * ([favorites]), always there to be taken off again. Private space apps never go on home.
 */
fun favoriteSuggestions(
    apps: List<LaunchableApp>,
    everyday: List<String>,
    favorites: List<AppKey>,
    todayMillis: Map<String, Long>?,
): List<LaunchableApp> {
    val offered = apps.filterNot { it.isPrivate }
    // Usage and everyday needs are Mono's own profile's; a work app with the same package is another app.
    // One with two launcher entries is offered once.
    val own = offered.filter { it.isMainProfile }.distinctBy { it.key.packageName }
    val used = own
        .map { it to (todayMillis?.get(it.key.packageName) ?: 0L) }
        .filter { (_, millis) -> millis >= MIN_USE_MS }
        .sortedByDescending { (_, millis) -> millis }
        .map { (app, _) -> app }
    val needed = everyday.mapNotNull { name -> own.find { it.key.packageName == name } }
    val onHome = favorites.mapNotNull { key -> offered.find { it.key == key } }
    return ((used + needed).distinct().take(MAX_SUGGESTED) + onHome).distinct()
}

/** How many apps are offered: few enough to read at a glance. */
internal const val MAX_SUGGESTED = 10

/** Less than a minute today is a glance, not an app the user lives in. */
internal const val MIN_USE_MS = 60_000L
