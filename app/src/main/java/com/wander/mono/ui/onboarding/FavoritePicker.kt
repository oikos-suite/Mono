package com.wander.mono.ui.onboarding

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.ToggleButtonShapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.wander.mono.R
import com.wander.mono.ui.components.rememberMonoHaptics

/**
 * The favourites step's apps as chips: a touch puts one on home, above, or takes it off again. The last
 * chip goes to every other app ([onOtherApp]). Past [CALM_LIMIT] a line says fewer is calmer; it never
 * refuses.
 */
@Composable
internal fun FavoritePicker(onOtherApp: () -> Unit, picker: FavoritePickerViewModel = viewModel()) {
    // Nothing until the apps are loaded: no chips would read as "no apps".
    val picks = picker.picks.collectAsStateWithLifecycle().value ?: return
    val motion = MaterialTheme.motionScheme
    val haptics = rememberMonoHaptics()
    Column {
        FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            picks.apps.forEach { app ->
                key(app.key) {
                    PickButton(app.label, app.key in picks.picked) {
                        haptics.segment()
                        picker.pick(app.key, it)
                    }
                }
            }
            TextButton(onOtherApp, Modifier.heightIn(min = PickHeight)) {
                Icon(painterResource(R.drawable.sym_add), null, Modifier.size(20.dp))
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.onboarding_favorites_other), style = MaterialTheme.typography.titleSmall)
            }
        }
        AnimatedVisibility(
            picks.picked.size > CALM_LIMIT,
            enter = expandVertically(motion.defaultSpatialSpec()) + fadeIn(motion.defaultEffectsSpec()),
            exit = shrinkVertically(motion.defaultSpatialSpec()) + fadeOut(motion.fastEffectsSpec()),
        ) {
            Text(
                stringResource(R.string.onboarding_favorites_calm),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
    }
}

/** An app that is on home, a pill on the accent, or not. */
@Composable
private fun PickButton(label: String, on: Boolean, onPick: (Boolean) -> Unit) {
    ToggleButton(
        checked = on,
        onCheckedChange = onPick,
        modifier = Modifier.heightIn(min = PickHeight),
        shapes = ToggleButtonShapes(
            shape = RoundedCornerShape(14.dp),
            pressedShape = RoundedCornerShape(18.dp),
            checkedShape = RoundedCornerShape(22.dp),
        ),
        colors = ToggleButtonDefaults.toggleButtonColors(MaterialTheme.colorScheme.surfaceContainerHigh),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Text(label, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

private val PickHeight = 44.dp

/** More favourites than this and the step suggests fewer (spec 7.1). */
private const val CALM_LIMIT = 9
