package com.wander.mono.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.wander.mono.R
import com.wander.mono.core.system.BundledWallpaper
import com.wander.mono.core.system.WallpaperTarget
import com.wander.mono.ui.components.PressMorph
import com.wander.mono.ui.components.expressivePress
import com.wander.mono.ui.components.instantPress
import com.wander.mono.ui.components.sheet.MonoSheet
import com.wander.mono.ui.components.sheet.SheetColumn
import com.wander.mono.ui.components.sheet.SheetOption
import com.wander.mono.ui.components.sheet.SheetOptions
import com.wander.mono.ui.components.sheet.SheetTitle

/**
 * Mono's bundled wallpapers as a row of previews; a tap asks where it goes (home, lock or both
 * screens) and sets it, with a snackbar for the outcome.
 */
@Composable
fun WallpapersSection(looks: LooksViewModel = viewModel()) {
    var picked by rememberSaveable { mutableStateOf<BundledWallpaper?>(null) }
    Column {
        SettingsLabel(R.string.wallpapers, Modifier.padding(horizontal = 16.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(BundledWallpaper.entries) { wallpaper -> WallpaperTile(wallpaper) { picked = wallpaper } }
        }
    }
    picked?.let { wallpaper ->
        WallpaperTargetSheet(
            wallpaper,
            onDismiss = { picked = null },
            onPick = { target -> looks.setWallpaper(wallpaper, target) },
        )
    }
}

@Composable
private fun WallpaperTile(wallpaper: BundledWallpaper, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    Box(
        Modifier
            .expressivePress(interaction, PressMorph.squarer(TileCorner))
            .instantPress(interaction)
            .size(TileWidth, TileHeight)
            .clip(RoundedCornerShape(TileCorner))
            .background(MaterialTheme.colorScheme.surfaceContainerHighest)
            .clickable(interaction, ripple(), role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.BottomStart,
    ) {
        WallpaperThumbnail(wallpaper.image, TileWidth, Modifier.fillMaxSize())
        // Its name reads on any picture over a shade of its own.
        Text(
            stringResource(wallpaper.label),
            style = MaterialTheme.typography.labelLarge,
            color = Color.White,
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = NAME_SHADE))))
                .padding(start = 12.dp, end = 12.dp, top = 28.dp, bottom = 12.dp),
        )
    }
}

/** Where the picked wallpaper goes, under a phone wearing it; the sheet slides away over it being set. */
@Composable
private fun WallpaperTargetSheet(
    wallpaper: BundledWallpaper,
    onDismiss: () -> Unit,
    onPick: (WallpaperTarget) -> Unit,
) {
    MonoSheet(onDismissRequest = onDismiss) { dismiss ->
        SheetColumn {
            Box(
                Modifier
                    .padding(bottom = 14.dp)
                    .align(Alignment.CenterHorizontally)
                    .border(4.dp, MaterialTheme.colorScheme.surfaceContainerHighest, RoundedCornerShape(PreviewCorner))
                    .padding(4.dp)
                    .size(PreviewWidth, PreviewHeight)
                    .clip(RoundedCornerShape(PreviewCorner - 4.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest),
            ) {
                WallpaperThumbnail(wallpaper.image, PreviewWidth, Modifier.fillMaxSize())
            }
            SheetTitle(stringResource(wallpaper.label), stringResource(R.string.wallpaper_set_on))
            SheetOptions(
                WallpaperTarget.entries.map { target ->
                    SheetOption(stringResource(target.label())) { dismiss { onPick(target) } }
                },
                columns = WallpaperTarget.entries.size,
            )
        }
    }
}

private fun WallpaperTarget.label(): Int = when (this) {
    WallpaperTarget.Home -> R.string.wallpaper_target_home
    WallpaperTarget.Lock -> R.string.wallpaper_target_lock
    WallpaperTarget.Both -> R.string.wallpaper_target_both
}

private val TileWidth = 96.dp
private val TileHeight = 160.dp
private val TileCorner = 24.dp

/** How dark the shade under a wallpaper's name gets: white text keeps its contrast on a pale one. */
private const val NAME_SHADE = 0.6f

private val PreviewWidth = 118.dp
private val PreviewHeight = 210.dp
private val PreviewCorner = 30.dp
