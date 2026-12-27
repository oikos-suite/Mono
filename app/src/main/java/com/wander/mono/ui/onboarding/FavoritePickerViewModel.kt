package com.wander.mono.ui.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wander.mono.core.apps.AppCatalog
import com.wander.mono.core.apps.AppKey
import com.wander.mono.core.apps.EverydayApps
import com.wander.mono.core.apps.LaunchableApp
import com.wander.mono.core.usage.AppUsage
import com.wander.mono.data.LauncherPrefs
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** The favourites step: the apps it offers, and those of them on home. */
data class FavoritePicks(val apps: List<LaunchableApp>, val picked: Set<AppKey>)

/**
 * The favourites step's chips. A tap changes home itself, there above them: nothing is held back to be
 * saved later. What is offered is worked out with each catalog load, never on a timer.
 */
@HiltViewModel
class FavoritePickerViewModel @Inject constructor(
    catalog: AppCatalog,
    usage: AppUsage,
    everyday: EverydayApps,
    private val prefs: LauncherPrefs,
) : ViewModel() {
    private val installed = catalog.apps
        .filterNotNull()
        .map { Installed(it, everyday.packages(), usage.todayMillisByPackage()) }

    /** Null until the apps are loaded. */
    val picks: StateFlow<FavoritePicks?> = combine(installed, prefs.favorites) { phone, favorites ->
        val offered = favoriteSuggestions(phone.apps, phone.everyday, favorites, phone.todayMillis)
        FavoritePicks(offered, favorites.toSet())
    }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    fun pick(key: AppKey, on: Boolean) {
        viewModelScope.launch { if (on) prefs.addFavorite(key) else prefs.removeFavorite(key) }
    }

    /** What this phone has, and what of it is used. */
    private class Installed(
        val apps: List<LaunchableApp>,
        val everyday: List<String>,
        val todayMillis: Map<String, Long>?,
    )
}
