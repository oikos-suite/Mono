package com.wander.mono.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wander.mono.R
import com.wander.mono.data.SearchHistory
import com.wander.mono.data.settings.SearchSettings
import com.wander.mono.data.settings.SettingsStore
import com.wander.mono.ui.MessageAction
import com.wander.mono.ui.UserMessages
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/**
 * Remembering recent searches: switching it off forgets what was remembered, so off always means
 * nothing is kept; Clear forgets it while leaving the switch on.
 */
@HiltViewModel
class SearchHistoryViewModel @Inject constructor(
    private val store: SettingsStore,
    private val history: SearchHistory,
    private val messages: UserMessages,
) : ViewModel() {
    /** Whether anything is remembered, for Clear to show only when there is something to clear. */
    val hasHistory: Flow<Boolean> = history.recent.map { it.isNotEmpty() }

    fun setRemembering(on: Boolean) {
        viewModelScope.launch {
            store.set(SearchSettings.RememberRecent, on)
            if (!on) history.clear()
        }
    }

    /** Offers Undo, which puts them all back. */
    fun clear() {
        viewModelScope.launch {
            val forgotten = history.recent.first()
            history.clear()
            messages.show(
                R.string.search_history_cleared,
                MessageAction(R.string.action_undo) { viewModelScope.launch { history.restore(forgotten) } },
            )
        }
    }
}
