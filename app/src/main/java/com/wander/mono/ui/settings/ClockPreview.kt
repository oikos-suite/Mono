package com.wander.mono.ui.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.wander.mono.ThemeViewModel
import com.wander.mono.ui.home.GlanceContent
import com.wander.mono.ui.home.HomeLook
import com.wander.mono.ui.home.HomeLookViewModel
import com.wander.mono.ui.home.homeScrimAlpha
import com.wander.mono.ui.home.scrimAlpha
import com.wander.mono.ui.theme.isDark

/**
 * The home clock as the settings below shape it, live, on the wallpaper as home shows it: a window cut
 * through the page. It takes the compact size home has in landscape, to stay over the rows without
 * eating the screen. Hidden from TalkBack, which reads the settings themselves.
 */
@Composable
internal fun ClockPreview(
    preview: ClockPreviewViewModel = viewModel(),
    looks: HomeLookViewModel = viewModel(),
    themes: ThemeViewModel = viewModel(),
) {
    val glance by preview.glance.collectAsStateWithLifecycle()
    val look by looks.look.collectAsStateWithLifecycle()
    val theme by themes.theme.collectAsStateWithLifecycle()
    val window = LocalWindowInfo.current.containerSize.height
    val room = with(LocalDensity.current) { (window * WINDOW_SHARE).toDp() }
    val black = theme?.let { it.amoledBlack && it.blackWallpaper && it.mode.isDark() } == true
    Box(
        Modifier
            .padding(start = 16.dp, end = 16.dp, bottom = 8.dp)
            .fillMaxWidth()
            .height(minOf(PreviewHeight, room))
            .wallpaperWindow(homeScrim(look), black)
            .clip(PreviewShape)
            .padding(horizontal = 24.dp)
            .clearAndSetSemantics {},
        contentAlignment = Alignment.Center,
    ) {
        // Its sources (the clock tick, battery and alarm broadcasts) answer only once registered.
        AnimatedVisibility(glance != null, enter = fadeIn(MaterialTheme.motionScheme.defaultEffectsSpec())) {
            glance?.let { GlanceContent(it, touch = null, Modifier.fillMaxWidth(), compact = true) }
        }
    }
}

/** The scrim home lays over the wallpaper for [look]. */
@Composable
private fun homeScrim(look: HomeLook): Color {
    val scheme = MaterialTheme.colorScheme
    val legible = remember(look.tone, scheme.surface, scheme.onSurface) {
        scrimAlpha(look.tone, scheme.surface.toArgb(), scheme.onSurface.toArgb())
    }
    return scheme.surface.copy(alpha = homeScrimAlpha(legible, look.textShadow, look.highContrast))
}

/**
 * Clears what the page has drawn there, so the wallpaper behind Mono's window shows, under [scrim]; just
 * black where home has no wallpaper ([black]), the window then being opaque.
 */
private fun Modifier.wallpaperWindow(scrim: Color, black: Boolean): Modifier = drawBehind {
    val corner = CornerRadius(PreviewCorner.toPx())
    if (black) {
        drawRoundRect(Color.Black, cornerRadius = corner)
    } else {
        drawRoundRect(Color.Black, cornerRadius = corner, blendMode = BlendMode.Clear)
        drawRoundRect(scrim, cornerRadius = corner)
    }
}

private val PreviewHeight = 184.dp
private val PreviewCorner = 32.dp
private val PreviewShape = RoundedCornerShape(PreviewCorner)

/** The most of the window it takes, for the rows to keep the rest on a short one. */
private const val WINDOW_SHARE = 0.3f
