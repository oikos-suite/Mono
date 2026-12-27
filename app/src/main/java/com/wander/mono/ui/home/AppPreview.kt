package com.wander.mono.ui.home

import com.wander.mono.core.apps.LaunchableApp
import com.wander.mono.core.notifications.NotificationPreview
import com.wander.mono.core.notifications.PackageUser
import com.wander.mono.ui.home.folders.flattenFolders

/**
 * The latest notification of [app], one of home's favourites or one of the quiet digest's. Keyed by the
 * app, not the notification, so what is open for it stays open when a newer message lands.
 */
data class AppPreview(val app: LaunchableApp, val preview: NotificationPreview) {
    val key: String get() = app.key.encode()
}

/** What this favourite's messages open, null when it has none to show. */
internal val HomeRow.App.messages: AppPreview? get() = preview?.let { AppPreview(app, it) }

/** Gives each favourite its app's latest notification; apps that are not favourites get none. */
internal fun withPreviews(rows: List<HomeRow>, previews: Map<PackageUser, NotificationPreview>): List<HomeRow> {
    if (previews.isEmpty()) return rows
    return rows.map { row ->
        val preview = (row as? HomeRow.App)?.app?.key?.let { previews[PackageUser(it.packageName, it.userSerial)] }
        if (preview == null) row else (row as HomeRow.App).copy(preview = preview)
    }
}

/** The messages an [AppPreview.key] stands for, of a favourite in a folder or not; null once they are gone. */
internal fun messagesFor(rows: List<HomeRow>?, key: String?): AppPreview? {
    if (key == null) return null
    return flattenFolders(rows.orEmpty()).firstNotNullOfOrNull { row ->
        (row as? HomeRow.App)?.messages?.takeIf { it.key == key }
    }
}
