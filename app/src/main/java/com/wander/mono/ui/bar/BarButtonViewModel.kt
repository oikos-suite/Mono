package com.wander.mono.ui.bar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wander.mono.core.apps.AppCatalog
import com.wander.mono.core.apps.AppKey
import com.wander.mono.core.apps.LaunchableApp
import com.wander.mono.data.HomeButtonApp
import com.wander.mono.data.LauncherPrefs
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * What home's round button opens: the chosen app while it is installed and in a profile that shows
 * it, else search. The choice itself is kept while its app is away (a paused profile, an update), so
 * the button takes it back once the app is listed again.
 */
@HiltViewModel
class BarButtonViewModel @Inject constructor(
    private val choice: HomeButtonApp,
    catalog: AppCatalog,
    prefs: LauncherPrefs,
) : ViewModel() {
    /** The app the button opens now; null means search. */
    val app: StateFlow<LaunchableApp?> = combine(choice.stored, catalog.apps) { key, apps ->
        key?.let { chosen -> apps?.firstOrNull { it.key == chosen } }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), null)

    /** What its sheet offers besides search: the favourites on home, and the app it opens now if it is not one. */
    val offered: StateFlow<List<LaunchableApp>> = combine(prefs.favorites, catalog.apps, app) { favorites, apps, now ->
        val installed = apps.orEmpty().associateBy { it.key }
        (favorites.mapNotNull(installed::get) + listOfNotNull(now)).distinctBy { it.key }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    fun choose(app: AppKey) {
        viewModelScope.launch { choice.set(app) }
    }

    fun useSearch() {
        viewModelScope.launch { choice.clear() }
    }

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
