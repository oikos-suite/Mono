package com.wander.mono.ui.settings

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.wander.mono.R
import com.wander.mono.data.settings.ThemePalette
import com.wander.mono.data.settings.ThemeSettings
import com.wander.mono.ui.components.rememberMonoHaptics
import com.wander.mono.ui.theme.colorScheme

/** The palette picker: a swatch per palette in the current light or [dark] scheme, the chosen one named above. */
@Composable
internal fun PaletteSetting(settings: SettingsViewModel, dark: Boolean) {
    val chosen = settings.collect(ThemeSettings.Palette) ?: return
    SettingBlock(
        stringResource(R.string.theme_palette),
        value = { SettingValue(stringResource(chosen.label())) },
    ) {
        Row(Modifier.fillMaxWidth().selectableGroup()) {
            ThemePalette.entries.forEach { palette ->
                PaletteSwatch(palette, dark, selected = palette == chosen, Modifier.weight(1f)) {
                    settings.set(ThemeSettings.Palette, palette)
                }
            }
        }
    }
}

/** A palette as its accent over its container: a circle, which squares up under a ring and a check once chosen. */
@Composable
private fun PaletteSwatch(
    palette: ThemePalette,
    dark: Boolean,
    selected: Boolean,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val scheme = palette.colorScheme(dark)
    val haptics = rememberMonoHaptics()
    val chosen = animateFloatAsState(
        if (selected) 1f else 0f,
        MaterialTheme.motionScheme.defaultSpatialSpec(),
        label = "swatch",
    )
    val ring = MaterialTheme.colorScheme.primary
    val name = stringResource(palette.label())
    Box(
        modifier
            .height(SwatchRow)
            .selectable(selected, interactionSource = null, indication = null, role = Role.RadioButton) {
                haptics.segment()
                onClick()
            }
            .semantics { contentDescription = name },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(SwatchSize)) { drawSwatch(scheme.primary, scheme.primaryContainer, ring, chosen.value) }
        Icon(
            painterResource(R.drawable.sym_check),
            contentDescription = null,
            tint = scheme.onPrimary,
            modifier = Modifier.size(SwatchCheck).graphicsLayer {
                scaleX = chosen.value.coerceAtLeast(0f)
                scaleY = scaleX
                alpha = chosen.value.coerceIn(0f, 1f)
            },
        )
    }
}

/** Two tones, [top] over [bottom], and a [ring] around them as far as they are [chosen] (0 to 1). */
private fun DrawScope.drawSwatch(top: Color, bottom: Color, ring: Color, chosen: Float) {
    val inset = SwatchRing.toPx() * 2 * chosen.coerceAtLeast(0f)
    val side = size.minDimension - inset * 2
    val corner = lerp(side / 2, ChosenCorner.toPx(), chosen).coerceIn(0f, side / 2)
    val shape = Path().apply {
        addRoundRect(RoundRect(Rect(Offset(inset, inset), Size(side, side)), CornerRadius(corner)))
    }
    clipPath(shape) {
        drawRect(top, size = Size(size.width, size.height / 2))
        drawRect(bottom, topLeft = Offset(0f, size.height / 2), size = Size(size.width, size.height / 2))
    }
    if (chosen > 0f) {
        val stroke = SwatchRing.toPx()
        drawRoundRect(
            ring,
            topLeft = Offset(stroke / 2, stroke / 2),
            size = Size(size.width - stroke, size.height - stroke),
            cornerRadius = CornerRadius(corner + inset),
            style = Stroke(stroke),
            alpha = chosen.coerceAtMost(1f),
        )
    }
}

private fun ThemePalette.label(): Int = when (this) {
    ThemePalette.Wallpaper -> R.string.theme_palette_wallpaper
    ThemePalette.Graphite -> R.string.theme_palette_graphite
    ThemePalette.Sand -> R.string.theme_palette_sand
    ThemePalette.Sage -> R.string.theme_palette_sage
    ThemePalette.Ocean -> R.string.theme_palette_ocean
    ThemePalette.Dusk -> R.string.theme_palette_dusk
    ThemePalette.Ember -> R.string.theme_palette_ember
}

private val SwatchRow = 48.dp
private val SwatchSize = 42.dp
private val SwatchCheck = 20.dp
private val SwatchRing = 2.dp
private val ChosenCorner = 12.dp
