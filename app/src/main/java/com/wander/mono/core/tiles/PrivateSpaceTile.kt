package com.wander.mono.core.tiles

import android.app.StatusBarManager
import android.content.ComponentName
import android.content.Context
import android.graphics.drawable.Icon
import android.os.Build
import androidx.annotation.RequiresApi
import com.wander.mono.R
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/** What came of asking for the Private space tile. */
enum class TileAnswer { Added, AlreadyThere, Declined, Failed }

/** Puts the Private space tile among the user's quick settings, which Android asks them about itself. */
@Singleton
class PrivateSpaceTile @Inject constructor(@ApplicationContext private val context: Context) {
    /** Before Android 13 a tile is only ever added by hand, from quick settings. */
    val canAsk: Boolean get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

    /** Asks, with Mono in front; [onAnswer] is called on the main thread. */
    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    fun ask(onAnswer: (TileAnswer) -> Unit) {
        context.getSystemService(StatusBarManager::class.java).requestAddTileService(
            ComponentName(context, PrivateSpaceTileService::class.java),
            context.getString(R.string.private_tile_label),
            Icon.createWithResource(context, R.drawable.sym_lock),
            context.mainExecutor,
        ) { onAnswer(tileAnswer(it)) }
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private fun tileAnswer(result: Int): TileAnswer = when (result) {
        StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ADDED -> TileAnswer.Added
        StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ALREADY_ADDED -> TileAnswer.AlreadyThere
        StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_NOT_ADDED -> TileAnswer.Declined
        else -> TileAnswer.Failed
    }
}
