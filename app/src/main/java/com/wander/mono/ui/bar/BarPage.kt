package com.wander.mono.ui.bar

import com.wander.mono.core.apps.LaunchableApp
import com.wander.mono.core.notifications.LiveActivity
import com.wander.mono.core.notifications.LiveActivityKind
import com.wander.mono.data.Focus
import com.wander.mono.ui.bar.media.HomePlayer

/** One thing going on that the bar can hold; with several, a swipe along the bar goes from one to the next. */
sealed interface BarPage {
    /** The same for as long as this goes on, whatever it says meanwhile. */
    val key: String

    /** Quiet mode is on, until [until] (epoch millis), 0 until it is turned off. */
    data class Quiet(val until: Long) : BarPage {
        override val key: String get() = "quiet"
    }

    /** Home is focused on [app] until [until] (epoch millis). */
    data class Focused(val app: LaunchableApp, val until: Long) : BarPage {
        override val key: String get() = "focus"
    }

    /** What is playing. */
    data class Music(val player: HomePlayer) : BarPage {
        override val key: String get() = "music"
    }

    /** An ongoing notification: a route, a timer, a download; [app] null when home cannot launch it. */
    data class Live(val activity: LiveActivity, val app: LaunchableApp?) : BarPage {
        override val key: String get() = "live:${activity.kind.name}:${activity.key}"
    }
}

/** Whether there is more to see by pulling the bar up; quiet mode and a focus say it all in one line. */
internal val BarPage.expands: Boolean get() = this is BarPage.Music || this is BarPage.Live

/**
 * The bar's pages, in the order a swipe goes through them: quiet mode and a focus, the route, the
 * timers, what plays, then whatever else is under way. In quiet mode only what helps with what the
 * user is doing stays: the player, a timer and directions, never a progress.
 */
internal fun barPages(
    quietUntil: Long?,
    focus: Focus?,
    player: HomePlayer?,
    activities: List<LiveActivity>,
    catalog: List<LaunchableApp>,
): List<BarPage> {
    val focused = focus?.let { on -> catalog.firstOrNull { it.key == on.app }?.let { BarPage.Focused(it, on.until) } }
    val live = activities
        .filter { quietUntil == null || it.kind != LiveActivityKind.Progress }
        .groupBy({ it.kind }) { BarPage.Live(it, catalog.appOf(it)) }
    return buildList {
        quietUntil?.let { add(BarPage.Quiet(it)) }
        focused?.let(::add)
        addAll(live[LiveActivityKind.Navigation].orEmpty())
        addAll(live[LiveActivityKind.Timer].orEmpty())
        player?.let { add(BarPage.Music(it)) }
        addAll(live[LiveActivityKind.Progress].orEmpty())
    }
}

private fun List<LaunchableApp>.appOf(activity: LiveActivity): LaunchableApp? = firstOrNull {
    it.key.packageName == activity.owner.packageName && it.key.userSerial == activity.owner.userSerial
}

/**
 * The page to show once the pages go from [before] to [now], with [current] on the bar: what has just
 * started takes it, except a progress, which only takes an empty bar; otherwise the one shown stays
 * for as long as it goes on.
 */
internal fun pageAfter(current: String?, before: List<BarPage>, now: List<BarPage>): String? {
    val started = now.firstOrNull { page -> page.takesTheBar && before.none { it.key == page.key } }
    val kept = now.firstOrNull { it.key == current }
    return (started ?: kept ?: now.firstOrNull())?.key
}

private val BarPage.takesTheBar: Boolean
    get() = (this as? BarPage.Live)?.activity?.kind != LiveActivityKind.Progress
