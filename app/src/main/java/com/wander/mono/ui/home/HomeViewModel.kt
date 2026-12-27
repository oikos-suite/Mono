package com.wander.mono.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wander.mono.core.apps.AppActions
import com.wander.mono.core.apps.AppCatalog
import com.wander.mono.core.apps.AppKey
import com.wander.mono.core.apps.LaunchSource
import com.wander.mono.core.apps.LaunchableApp
import com.wander.mono.core.calendar.CalendarEvents
import com.wander.mono.core.media.ListeningDevices
import com.wander.mono.core.media.MediaSessions
import com.wander.mono.core.media.MediaState
import com.wander.mono.core.notifications.ListenerAccess
import com.wander.mono.core.notifications.NotificationCounts
import com.wander.mono.core.notifications.NotificationPreview
import com.wander.mono.core.notifications.NotificationPreviews
import com.wander.mono.core.notifications.PackageUser
import com.wander.mono.core.notifications.QuietDigest
import com.wander.mono.core.quiet.QuietMode
import com.wander.mono.core.system.Battery
import com.wander.mono.core.system.SystemTime
import com.wander.mono.core.widgets.Widgets
import com.wander.mono.data.FocusedFavorite
import com.wander.mono.data.HeadphoneApps
import com.wander.mono.data.HomeFolders
import com.wander.mono.data.LauncherPrefs
import com.wander.mono.data.LiveRowPrefs
import com.wander.mono.data.MutedApps
import com.wander.mono.data.Routines
import com.wander.mono.data.settings.BadgeSettings
import com.wander.mono.data.settings.ClockSettings
import com.wander.mono.data.settings.PreviewSettings
import com.wander.mono.data.settings.SettingsStore
import com.wander.mono.data.settings.clockLook
import com.wander.mono.ui.UserMessages
import com.wander.mono.ui.home.folders.withFolders
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class HomeViewModel @Inject constructor(
    catalog: AppCatalog,
    prefs: LauncherPrefs,
    counts: NotificationCounts,
    previews: NotificationPreviews,
    settings: SettingsStore,
    time: SystemTime,
    battery: Battery,
    liveRows: LiveRowPrefs,
    quiet: QuietMode,
    calendar: CalendarEvents,
    widgets: Widgets,
    listening: ListeningDevices,
    headphoneApps: HeadphoneApps,
    folders: HomeFolders,
    muted: MutedApps,
    routines: Routines,
    media: MediaSessions,
    digest: QuietDigest,
    focus: FocusedFavorite,
    private val listenerAccess: ListenerAccess,
    private val actions: AppActions,
    private val messages: UserMessages,
) : ViewModel() {
    /** The latest notification per app, while previews are on, minus rows switched off and muted apps. */
    private val shownPreviews: Flow<Map<PackageUser, NotificationPreview>> = combine(
        previews.previews,
        settings[PreviewSettings.ShowPreviews],
        liveRows.hidden,
        muted.apps,
    ) { all, on, hidden, off -> if (on) all.unlessHidden(hidden).unmuted(off) else emptyMap() }

    /** What came in during the quiet session that just ended, until home has shown it. */
    private val shownDigest: Flow<DigestRow?> =
        combine(digest.away, catalog.apps.filterNotNull(), muted.apps, shownPreviews, ::digestRow)

    /**
     * Null until the catalog is loaded, so an empty home is never shown by mistake. Apps muted on
     * home lose their badge and messages here; the quiet digest comes after quiet mode, folders group
     * the result, and a focus sets everything but its favourite aside last.
     */
    val rows: StateFlow<List<HomeRow>?> = combine(
        prefs.favorites,
        catalog.apps.filterNotNull(),
        combine(counts.counts, muted.apps) { all, off -> all.unmuted(off) },
        media.state.map { it == MediaState.NoAccess }.distinctUntilChanged(),
        settings[BadgeSettings.ShowCounts],
        ::assembleHomeRows,
    ).combine(shownPreviews, ::withPreviews)
        .combine(widgets.placed, ::withWidgetRows)
        .combine(quiet.state, ::quietHomeRows)
        .combine(shownDigest, ::withDigest)
        .combine(folders.folders, ::withFolders)
        .combine(activeFocus(focus.stored, focus::end), ::withFocus)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), null)

    /**
     * The favourites to show first: the ones chosen for headphones, while some are connected, and
     * those of the routines on right now.
     */
    val lifted: StateFlow<Set<AppKey>> = combine(
        combine(listening.connected, headphoneApps.apps) { connected, apps -> if (connected) apps else emptySet() },
        routineApps(routines.routines, time.changed),
    ) { headphones, routine -> headphones + routine }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptySet())

    /** The head of home: the clock, its line and the day under it. */
    val glance: StateFlow<Glance> = combine(
        combine(time.now, time.nextAlarm, calendar.agenda) { now, alarm, agenda ->
            Glance(now, alarmWithinDay(alarm, now), agenda)
        },
        // The battery receiver is registered only while the line may show it.
        settings[ClockSettings.ShowBattery].flatMapLatest { on -> if (on) battery.state else flowOf(null) },
        quiet.enabled,
        rows.map { focusedRow(it) != null }.distinctUntilChanged(),
        settings.clockLook(),
    ) { base, power, quietOn, focused, look ->
        base.copy(battery = glanceBattery(power), quiet = quietOn, focused = focused, look = look)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
        Glance(System.currentTimeMillis()),
    )

    private val mutableJustAdded = MutableStateFlow<AppKey?>(null)

    /** The favourite just added, until its row has pulsed (spec 7.2). */
    val justAdded: StateFlow<AppKey?> = mutableJustAdded.asStateFlow()

    init {
        // Whichever way it came (sheet, edit mode's picker), an addition shows as one more key.
        viewModelScope.launch {
            var before: List<AppKey>? = null
            prefs.favorites.collect { after ->
                before?.let { addedFavorite(it, after) }?.let { mutableJustAdded.value = it }
                before = after
            }
        }
    }

    fun pulsed(key: AppKey) {
        mutableJustAdded.compareAndSet(key, null)
    }

    fun launch(app: LaunchableApp, source: LaunchSource?) {
        messages.report(actions.launch(app.key, source))
    }

    fun openListenerSettings() {
        messages.report(listenerAccess.openSettings())
    }

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
