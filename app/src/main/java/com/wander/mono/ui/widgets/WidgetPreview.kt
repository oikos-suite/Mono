package com.wander.mono.ui.widgets

import android.appwidget.AppWidgetProviderInfo
import android.content.Context
import android.graphics.drawable.Drawable
import android.os.Build
import android.view.View
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.graphics.drawable.toBitmap
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** What the picker can show for a widget, cheapest real picture first. */
private sealed interface Preview {
    data class Picture(val image: ImageBitmap) : Preview

    /** Android 12+ preview layout, inflated from the provider's own resources. */
    data object Layout : Preview

    data class Icon(val image: ImageBitmap) : Preview
}

/**
 * The provider's preview image, else (Android 12+, main profile) its preview layout, else its icon, as
 * large as it fits in the room it is given; nothing while it loads, or when the provider has none of these.
 */
@Composable
internal fun WidgetPreview(
    info: AppWidgetProviderInfo,
    isMainProfile: Boolean,
    createPreview: (Context, AppWidgetProviderInfo) -> View,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val preview by produceState<Preview?>(null, info) {
        value = withContext(Dispatchers.IO) { loadPreview(context, info, isMainProfile) }
    }
    Box(modifier, contentAlignment = Alignment.CenterStart) {
        when (val shown = preview) {
            is Preview.Picture -> Image(
                shown.image,
                contentDescription = null,
                contentScale = ContentScale.Fit,
                alignment = Alignment.CenterStart,
                modifier = Modifier.fillMaxSize(),
            )
            Preview.Layout -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                AndroidView(factory = { createPreview(it, info) }, modifier = Modifier.shrinkToFit(info.leastSize()))
            }
            is Preview.Icon -> Image(shown.image, contentDescription = null, modifier = Modifier.size(ICON_SIZE))
            null -> Unit
        }
    }
}

private fun loadPreview(context: Context, info: AppWidgetProviderInfo, isMainProfile: Boolean): Preview? {
    val maxPx = (MAX_PICTURE.value * context.resources.displayMetrics.density).toInt()
    val picture = info.loadPreviewImage(context, 0)
    // A preview layout is inflated with the package's resources as Mono's own profile sees them.
    val hasLayout = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && info.previewLayout != 0 && isMainProfile
    return when {
        picture != null -> Preview.Picture(picture.scaledBitmap(maxPx))
        hasLayout -> Preview.Layout
        else -> info.loadIcon(context, context.resources.displayMetrics.densityDpi)?.let {
            Preview.Icon(it.scaledBitmap(maxPx))
        }
    }
}

/** Large preview images are scaled down to [maxPx] on their longer side before they are kept. */
private fun Drawable.scaledBitmap(maxPx: Int): ImageBitmap {
    val width = intrinsicWidth.takeIf { it > 0 } ?: maxPx
    val height = intrinsicHeight.takeIf { it > 0 } ?: maxPx
    val scale = minOf(1f, maxPx.toFloat() / maxOf(width, height))
    return toBitmap((width * scale).toInt().coerceAtLeast(1), (height * scale).toInt().coerceAtLeast(1))
        .asImageBitmap()
}

/** The least room the provider asks for, in pixels: the size its preview layout is drawn for. */
private fun AppWidgetProviderInfo.leastSize() = IntSize(minWidth.coerceAtLeast(1), minHeight.coerceAtLeast(1))

/** Laid out at [size] as on home, then drawn as small as the room asks, rather than squeezed into it. */
private fun Modifier.shrinkToFit(size: IntSize): Modifier = layout { measurable, room ->
    val placeable = measurable.measure(Constraints.fixed(size.width, size.height))
    val scale = minOf(1f, room.maxWidth / size.width.toFloat(), room.maxHeight / size.height.toFloat())
    layout((size.width * scale).roundToInt(), (size.height * scale).roundToInt()) {
        placeable.placeWithLayer(0, 0) {
            scaleX = scale
            scaleY = scale
            transformOrigin = TransformOrigin(0f, 0f)
        }
    }
}

/** The longer side of a picture kept in memory: a card's width, as sharp as any screen shows it. */
private val MAX_PICTURE = 240.dp
private val ICON_SIZE = 48.dp
