package com.wander.mono.ui.bar

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wander.mono.core.apps.AppActions
import com.wander.mono.core.apps.AppCatalog
import com.wander.mono.core.media.MediaSessions
import com.wander.mono.core.media.MediaState
import com.wander.mono.core.media.PlayerApp
import com.wander.mono.core.media.collapsedWhenPaused
import com.wander.mono.core.notifications.LiveActivities
import com.wander.mono.core.notifications.NotificationActions
import com.wander.mono.core.notifications.PreviewAction
import com.wander.mono.core.quiet.QuietMode
import com.wander.mono.core.siblings.WandaUpNext
import com.wander.mono.data.FocusedFavorite
import com.wander.mono.data.LiveRowPrefs
import com.wander.mono.data.MutedApps
import com.wander.mono.data.settings.MediaSettings
import com.wander.mono.data.settings.QuietSettings
import com.wander.mono.data.settings.SettingsStore
import com.wander.mono.data.settings.liveActivityKinds
import com.wander.mono.ui.UserMessages
import com.wander.mono.ui.bar.media.HomePlayer
import com.wander.mono.ui.bar.media.MediaControls
import com.wander.mono.ui.bar.media.homePlayer
import com.wander.mono.ui.home.QuietTimer
import com.wander.mono.ui.home.activeFocus
import com.wander.mono.ui.home.unlessMuted
import com.wander.mono.ui.home.unmuted
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/** What the bar holds ([pages]) and what its buttons do. */
@HiltViewModel
class BarViewModel @Inject constructor(
    catalog: AppCatalog,
    settings: SettingsStore,
    liveActivities: LiveActivities,
    liveRows: LiveRowPrefs,
    muted: MutedApps,
    quiet: QuietMode,
    wandaUpNext: WandaUpNext,
    private val focus: FocusedFavorite,
    private val quietTimer: QuietTimer,
    private val media: MediaSessions,
    private val playerApp: PlayerApp,
    private val notifications: NotificationActions,
    private val apps: AppActions,
    private val messages: UserMessages,
) : ViewModel(), MediaControls {
    /**
     * What plays, while the user has the player on, its app is not muted on home and it has not been
     * paused as long as the user lets it linger (spec 7.6).
     */
    val player: StateFlow<HomePlayer?> = combine(
        combine(
            wandaUpNext.fill(
                media.state.collapsedWhenPaused(
                    settings[MediaSettings.PausedHideAfter].map { it.millis },
                    SystemClock::elapsedRealtime,
                ),
            ),
            muted.apps,
        ) { state: MediaState, off -> state.unlessMuted(off) },
        catalog.apps.filterNotNull(),
        settings[MediaSettings.ShowPlayer],
        ::homePlayer,
    ).stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), null)

    /**
     * Everything going on, null until it is known: quiet mode, the focus, the player, and the ongoing
     * notifications whose kind is on in settings, whose row is not switched off and whose app is not
     * muted on home.
     */
    val pages: StateFlow<List<BarPage>?> = combine(
        combine(quiet.enabled, settings[QuietSettings.Until]) { on, until -> until.takeIf { on } },
        activeFocus(focus.stored, focus::end),
        player,
        combine(
            combine(liveActivities.activities, liveRows.hidden, settings.liveActivityKinds(), ::liveActivitiesShown),
            muted.apps,
        ) { live, off -> live.unmuted(off) },
        catalog.apps.filterNotNull(),
        ::barPages,
    ).stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), null)

    /** The user's choices for the player. */
    val music: StateFlow<BarMusic> = combine(
        settings[MediaSettings.ExpandedByDefault],
        settings[MediaSettings.SwipeToSkip],
        ::BarMusic,
    ).stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), BarMusic())

    /** What [page]'s notification opens, or its app when it opens nothing. */
    fun open(page: BarPage.Live) {
        val opened = notifications.open(page.activity) ?: page.app?.let { apps.launch(it.key) }
        opened?.let(messages::report)
    }

    fun fire(action: PreviewAction) {
        messages.report(notifications.fire(action))
    }

    fun endQuiet() {
        viewModelScope.launch { quietTimer.endNow() }
    }

    fun extendQuiet() {
        viewModelScope.launch { quietTimer.extendByHour(System.currentTimeMillis()) }
    }

    fun endFocus() {
        viewModelScope.launch { focus.end() }
    }

    override fun togglePlayPause() = media.togglePlayPause()

    override fun skipNext() = media.skipNext()

    override fun skipPrevious() = media.skipPrevious()

    override fun seekTo(positionMs: Long) = media.seekTo(positionMs)

    override fun playQueueItem(id: Long) = media.skipToQueueItem(id)

    override fun openOutputSwitcher() = media.openOutputSwitcher()

    override fun openPlayer() {
        val shown = player.value ?: return
        messages.report(playerApp.open(shown.media.packageName, shown.app?.key))
    }

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
