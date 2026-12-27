package com.wander.mono.ui.settings

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.wander.mono.R
import com.wander.mono.ui.components.readableColumn

/**
 * One settings page: a large title that collapses over a list of [content], lit from above in the page's
 * [tone] while the title is large. [preview] stays under the title as the list scrolls. [sides] are the
 * window's side edges the page meets; [onBack] is null where there is nothing to go back to.
 */
@Composable
internal fun SettingsPage(
    @StringRes title: Int,
    onBack: (() -> Unit)?,
    modifier: Modifier = Modifier,
    tone: Color = Color.Transparent,
    sides: WindowInsetsSides = WindowInsetsSides.Horizontal,
    preview: (@Composable () -> Unit)? = null,
    content: LazyListScope.() -> Unit,
) {
    val surface = MaterialTheme.colorScheme.surface
    val scroll = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    Scaffold(
        modifier = modifier.fillMaxSize().nestedScroll(scroll.nestedScrollConnection),
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onSurface,
        topBar = {
            LargeFlexibleTopAppBar(
                title = { Text(stringResource(title), fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    if (onBack != null) {
                        IconButton(onClick = onBack) {
                            Icon(painterResource(R.drawable.sym_arrow_back), stringResource(R.string.action_back))
                        }
                    }
                },
                scrollBehavior = scroll,
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    scrolledContainerColor = Color.Transparent,
                ),
                // safeDrawing, not the default system bars: a landscape cutout must not cover the back arrow.
                windowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top + sides),
            )
        },
        // The top bar pads the status bar itself; the list pads the bottom, the sides come below.
        contentWindowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom),
    ) { padding ->
        // The bar spans the window; the rows sit in the centred readable column, inside the
        // side insets so a landscape cutout pushes the column only when it reaches it. The list
        // starts under the bar and the preview rather than scrolling beneath them, which need no
        // ground of their own then.
        Column(
            Modifier
                .fillMaxSize()
                .toneGlow(surface, tone) { 1f - scroll.state.collapsedFraction }
                .padding(top = padding.calculateTopPadding())
                .windowInsetsPadding(WindowInsets.safeDrawing.only(sides))
                .readableColumn(),
        ) {
            preview?.invoke()
            LazyColumn(
                Modifier.fillMaxWidth().weight(1f),
                contentPadding = PaddingValues(bottom = padding.calculateBottomPadding() + PageEndSpace),
                content = content,
            )
        }
    }
}

/**
 * A page's [surface] under a soft light of [tone] at its top, as strong as [strength] (0 to 1); none on
 * pure black, which is there to keep those pixels off.
 */
private fun Modifier.toneGlow(surface: Color, tone: Color, strength: () -> Float): Modifier = drawWithCache {
    val center = Offset(size.width / 2, GlowRise.toPx())
    val radius = maxOf(size.width * GLOW_WIDTH, 1f)
    val glow = Brush.radialGradient(listOf(tone, tone.copy(alpha = 0f)), center, radius)
    onDrawBehind {
        drawRect(surface)
        val seen = if (surface == Color.Black) 0f else strength().coerceIn(0f, 1f)
        // Wider than it is tall, as light falling across the top.
        if (seen > 0f) {
            clipRect {
                scale(1f, GLOW_FLATNESS, center) { drawCircle(glow, radius, center, alpha = GLOW_ALPHA * seen) }
            }
        }
    }
}

/** Room under a page's last group, so it ends on a margin rather than at the window's edge. */
private val PageEndSpace = 32.dp

/** How far down the light starts. */
private val GlowRise = 20.dp

/** The light's reach, as a part of the page's width. */
private const val GLOW_WIDTH = 0.72f
private const val GLOW_FLATNESS = 0.62f
private const val GLOW_ALPHA = 0.55f
