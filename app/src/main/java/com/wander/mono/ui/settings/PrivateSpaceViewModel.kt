package com.wander.mono.ui.settings

import android.os.Build
import androidx.lifecycle.ViewModel
import com.wander.mono.R
import com.wander.mono.core.apps.ActionResult
import com.wander.mono.core.apps.PrivateSpace
import com.wander.mono.core.apps.PrivateSpaceState
import com.wander.mono.core.tiles.PrivateSpaceTile
import com.wander.mono.core.tiles.TileAnswer
import com.wander.mono.ui.UserMessages
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.StateFlow

/** The private space in settings: its state, its lock and its Quick Settings tile. */
@HiltViewModel
class PrivateSpaceViewModel @Inject constructor(
    private val space: PrivateSpace,
    private val tile: PrivateSpaceTile,
    private val messages: UserMessages,
) : ViewModel() {
    val state: StateFlow<PrivateSpaceState> = space.state

    val canAddTile: Boolean get() = tile.canAsk

    fun setLocked(locked: Boolean) {
        messages.report(space.setLocked(locked))
    }

    fun addTile() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        tile.ask { answer ->
            when (answer) {
                TileAnswer.Added -> messages.show(R.string.private_tile_added)
                TileAnswer.AlreadyThere -> messages.show(R.string.private_tile_already)
                TileAnswer.Declined -> Unit
                TileAnswer.Failed -> messages.report(ActionResult.Failed(R.string.private_tile_failed))
            }
        }
    }
}
