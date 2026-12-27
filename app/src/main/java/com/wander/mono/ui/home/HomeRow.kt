package com.wander.mono.ui.home

import com.wander.mono.core.apps.LaunchableApp
import com.wander.mono.core.notifications.NotificationPreview
import com.wander.mono.ui.components.AppBadge

/**
 * One row of the home list. What an app has to say is part of its row and opens in place, under its name;
 * a widget is a row of its own, next to the app it belongs to. What is going on right now (the playing
 * media, a timer, a route) is not a row: it is on the bar under the thumb.
 */
sealed interface HomeRow {
    /** Stable `LazyColumn` key. */
    val key: String

    /**
     * A favourite. Its latest notification ([preview]) is the line under its name and what its badge opens in
     * place; while home is focused on it, [focusedUntil] (epoch millis) is what the line says instead.
     */
    data class App(
        val app: LaunchableApp,
        val badge: AppBadge,
        val preview: NotificationPreview? = null,
        val focusedUntil: Long? = null,
    ) : HomeRow {
        override val key: String get() = "app:${app.key.encode()}"
    }

    /**
     * Favourites the user grouped, where the first of them is in the saved order; tapping it shows
     * its [apps] under it. Its [badge] adds theirs up.
     */
    data class Folder(val id: String, val name: String, val apps: List<App>, val badge: AppBadge) : HomeRow {
        override val key: String get() = "folder:$id"
    }

    /** Notification access is missing, so there are no dots and nothing playing on the bar. */
    data object ListenerPrompt : HomeRow {
        override val key: String get() = "listener-prompt"
    }
}
