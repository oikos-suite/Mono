package com.wander.mono.ui.settings

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.wander.mono.R
import com.wander.mono.data.settings.IconSettings
import com.wander.mono.data.settings.IconShape
import com.wander.mono.ui.components.rememberMonoHaptics
import com.wander.mono.ui.theme.toMask

/** The shape app icons are cut to, each choice drawn in its own shape, the chosen one named above them. */
@Composable
internal fun IconShapeSetting(settings: SettingsViewModel) {
    val chosen = settings.collect(IconSettings.Shape) ?: return
    SettingBlock(
        stringResource(R.string.settings_icon_shape),
        value = { SettingValue(stringResource(chosen.label())) },
    ) {
        Row(Modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.SpaceBetween) {
            IconShape.entries.forEach { shape ->
                ShapeButton(shape, selected = shape == chosen) { settings.set(IconSettings.Shape, shape) }
            }
        }
    }
}

/** One shape on its button; the system's own, which only Android knows, is a circle with a gear. */
@Composable
private fun ShapeButton(shape: IconShape, selected: Boolean, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val motion = MaterialTheme.motionScheme
    val haptics = rememberMonoHaptics()
    val name = stringResource(shape.label())
    val ground by animateColorAsState(
        if (selected) scheme.secondaryContainer else Color.Transparent,
        motion.fastEffectsSpec(),
        label = "shape ground",
    )
    val fill by animateColorAsState(
        if (selected) scheme.primary else scheme.outline,
        motion.fastEffectsSpec(),
        label = "shape fill",
    )
    val grown = animateFloatAsState(if (selected) CHOSEN_SCALE else 1f, motion.defaultSpatialSpec(), label = "shape")
    Box(
        Modifier
            .size(ButtonSize)
            .clip(MaterialTheme.shapes.large)
            .background(ground)
            .selectable(selected, role = Role.RadioButton) {
                haptics.segment()
                onClick()
            }
            .semantics { contentDescription = name },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .size(ShapeSize)
                .graphicsLayer {
                    scaleX = grown.value
                    scaleY = grown.value
                }
                .background(fill, shape.toMask() ?: CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (shape == IconShape.System) {
                Icon(painterResource(R.drawable.sym_settings), null, Modifier.size(20.dp), scheme.surface)
            }
        }
    }
}

private fun IconShape.label(): Int = when (this) {
    IconShape.System -> R.string.settings_icon_shape_system
    IconShape.Circle -> R.string.settings_icon_shape_circle
    IconShape.Squircle -> R.string.settings_icon_shape_squircle
    IconShape.Cookie -> R.string.settings_icon_shape_cookie
    IconShape.Clover -> R.string.settings_icon_shape_clover
}

private val ButtonSize = 56.dp
private val ShapeSize = 40.dp
private const val CHOSEN_SCALE = 1.05f
