package com.wander.mono.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wander.mono.core.apps.AppCatalog
import com.wander.mono.core.apps.AppKey
import com.wander.mono.core.apps.LaunchableApp
import com.wander.mono.core.usage.AppUsage
import com.wander.mono.data.UsageLimits
import com.wander.mono.ui.UserMessages
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** One app's daily limit, in [minutes], and its time in front today; null when it cannot be read. */
class AppLimit(val app: LaunchableApp, val minutes: Int, val usedToday: Long?)

/**
 * Screen time in settings: whether usage access is granted, re-read when settings come back to the screen
 * (no event exists), and the apps that have a daily limit.
 */
@HiltViewModel
class ScreenTimeViewModel @Inject constructor(
    private val usage: AppUsage,
    private val usageLimits: UsageLimits,
    catalog: AppCatalog,
    private val messages: UserMessages,
) : ViewModel() {
    private val mutableGranted = MutableStateFlow(usage.isGranted())
    val granted: StateFlow<Boolean> = mutableGranted.asStateFlow()

    /** Today's times, read once each time settings come to the screen; null until then and without access. */
    private val today = MutableStateFlow<Map<String, Long>?>(null)

    /** The installed apps with a limit, A to Z. */
    val limits: StateFlow<List<AppLimit>> = combine(
        usageLimits.limits,
        catalog.apps.filterNotNull(),
        today,
    ) { limits, apps, times ->
        apps.mapNotNull { app ->
            val minutes = limits[app.key] ?: return@mapNotNull null
            // Only Mono's own profile can be read.
            val used = times?.let { if (app.isMainProfile) it[app.key.packageName] ?: 0L else null }
            AppLimit(app, minutes, used)
        }.sortedBy { it.app.label.lowercase() }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    fun recheck() {
        mutableGranted.value = usage.isGranted()
        viewModelScope.launch { today.value = usage.todayMillisByPackage() }
    }

    fun openSettings() {
        messages.report(usage.openSettings())
    }

    /** A null [minutes] removes the limit. */
    fun setLimit(app: AppKey, minutes: Int?) {
        viewModelScope.launch { usageLimits.set(app, minutes) }
    }

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
