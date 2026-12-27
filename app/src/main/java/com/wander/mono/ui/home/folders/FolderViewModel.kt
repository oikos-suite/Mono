package com.wander.mono.ui.home.folders

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wander.mono.core.apps.AppKey
import com.wander.mono.data.HomeFolder
import com.wander.mono.data.HomeFolders
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Folders on home: which are open, and the options sheet of one. What is open survives rotation.
 */
@HiltViewModel
class FolderViewModel @Inject constructor(
    private val savedState: SavedStateHandle,
    private val store: HomeFolders,
) : ViewModel() {
    // Eager: closing a folder around a launched app reads it without anything on screen collecting it.
    val folders: StateFlow<List<HomeFolder>> =
        store.folders.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val mutableOpen = MutableStateFlow(savedState.get<ArrayList<String>>(OPEN).orEmpty().toSet())

    /** The ids of the folders showing their apps. */
    val open: StateFlow<Set<String>> = mutableOpen.asStateFlow()

    /** The folder whose options are showing; null when none is, or it was just dissolved. */
    val options: StateFlow<HomeFolder?> = combine(
        savedState.getStateFlow<String?>(OPTIONS, null),
        folders,
    ) { id, all -> all.firstOrNull { it.id == id } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), null)

    fun toggle(id: String) = setOpen(if (id in mutableOpen.value) mutableOpen.value - id else mutableOpen.value + id)

    /** Closes the folder holding [app], once the app is launched from it, so home is tidy on return. */
    fun closeAround(app: AppKey) {
        val holding = folders.value.filter { app in it.apps }.mapTo(HashSet()) { it.id }
        if (holding.any { it in mutableOpen.value }) setOpen(mutableOpen.value - holding)
    }

    fun showOptions(id: String?) {
        savedState[OPTIONS] = id
    }

    /** A new folder called [name] in place of [app], which goes in it; a blank name changes nothing. */
    fun create(name: String, app: AppKey) {
        viewModelScope.launch { store.create(name, app) }
    }

    fun rename(id: String, name: String) {
        viewModelScope.launch { store.rename(id, name) }
    }

    fun addTo(id: String, app: AppKey) {
        viewModelScope.launch { store.add(id, app) }
    }

    fun takeOut(app: AppKey) {
        viewModelScope.launch { store.remove(app) }
    }

    /** Its apps stay on home, where they are; nothing to undo. */
    fun dissolve(id: String) {
        setOpen(mutableOpen.value - id)
        viewModelScope.launch { store.dissolve(id) }
    }

    private fun setOpen(ids: Set<String>) {
        mutableOpen.value = ids
        savedState[OPEN] = ArrayList(ids)
    }

    private companion object {
        const val OPEN = "open_folders"
        const val OPTIONS = "folder_options"
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
