package com.wander.mono.ui

import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import com.wander.mono.ui.bar.BarRoom

/**
 * Mono's error and confirmation messages from [launcher], with their Undo where one is offered and
 * a reject haptic for failures, as a snackbar above the bottom inset and clear of the bar under home
 * and the drawer. Over settings ([overSettings]) nothing is there, so it sits on the inset itself.
 */
@Composable
fun LauncherSnackbar(
    launcher: LauncherViewModel,
    overSettings: Boolean,
    modifier: Modifier = Modifier,
) {
    val snackbar = remember { SnackbarHostState() }
    val resources = LocalResources.current
    val view = LocalView.current
    LaunchedEffect(launcher) {
        launcher.messages.collect { message ->
            if (message.isError) view.rejectHaptic()
            val action = message.action
            val result = snackbar.showSnackbar(
                message = if (message.args.isEmpty()) {
                    resources.getString(message.text)
                } else {
                    resources.getString(message.text, *message.args.toTypedArray())
                },
                actionLabel = action?.let { resources.getString(it.label) },
                duration = if (action == null) SnackbarDuration.Short else SnackbarDuration.Long,
            )
            if (result == SnackbarResult.ActionPerformed) action?.onAction?.invoke()
        }
    }
    val clearance by animateDpAsState(
        if (overSettings) 0.dp else BarRoom,
        MaterialTheme.motionScheme.defaultSpatialSpec(),
    )
    SnackbarHost(
        snackbar,
        modifier
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom))
            // The expressive spring overshoots: on its way to 0 it would dip below, which padding refuses.
            .padding(bottom = clearance.coerceAtLeast(0.dp)),
    )
}

/** A failure is felt as well as read (spec 6); the reject pattern only exists from Android 11. */
private fun View.rejectHaptic() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) performHapticFeedback(HapticFeedbackConstants.REJECT)
}
