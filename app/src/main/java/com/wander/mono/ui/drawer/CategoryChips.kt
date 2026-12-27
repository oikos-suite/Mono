package com.wander.mono.ui.drawer

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.wander.mono.R
import com.wander.mono.core.apps.AppCategory
import com.wander.mono.ui.theme.schemeAnimateItem

/**
 * The categories with apps in the list, as one scrolling row of toggles rising from the bar while
 * [visible]: every app first, then each category; the [selected] one stands on the accent.
 */
@Composable
internal fun CategoryChips(
    visible: Boolean,
    categories: List<AppCategory>,
    selected: AppCategory?,
    onSelect: (AppCategory?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val motion = MaterialTheme.motionScheme
    AnimatedVisibility(
        visible = visible && categories.isNotEmpty(),
        modifier = modifier,
        enter = slideInVertically(motion.defaultSpatialSpec()) { it / 2 } + fadeIn(motion.defaultEffectsSpec()),
        exit = slideOutVertically(motion.fastSpatialSpec()) { it / 2 } + fadeOut(motion.fastEffectsSpec()),
    ) {
        LazyRow(
            Modifier.fillMaxWidth().padding(bottom = 8.dp).selectableGroup(),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item(key = "all") { CategoryToggle(R.string.category_all, selected == null) { onSelect(null) } }
            items(categories, key = { it.name }) { category ->
                CategoryToggle(categoryLabel(category), category == selected, schemeAnimateItem()) {
                    onSelect(category)
                }
            }
        }
    }
}

@Composable
private fun CategoryToggle(
    @StringRes label: Int,
    chosen: Boolean,
    modifier: Modifier = Modifier,
    onChoose: () -> Unit,
) {
    ToggleButton(
        checked = chosen,
        onCheckedChange = { onChoose() },
        modifier = modifier.semantics { role = Role.RadioButton },
        shapes = ToggleButtonDefaults.shapesFor(ButtonDefaults.MinHeight),
        colors = ToggleButtonDefaults.toggleButtonColors(MaterialTheme.colorScheme.surfaceContainerHigh),
    ) {
        Text(stringResource(label))
    }
}

@StringRes
private fun categoryLabel(category: AppCategory): Int = when (category) {
    AppCategory.Games -> R.string.category_games
    AppCategory.Audio -> R.string.category_audio
    AppCategory.Video -> R.string.category_video
    AppCategory.Image -> R.string.category_image
    AppCategory.Social -> R.string.category_social
    AppCategory.News -> R.string.category_news
    AppCategory.Maps -> R.string.category_maps
    AppCategory.Productivity -> R.string.category_productivity
    AppCategory.Accessibility -> R.string.category_accessibility
    AppCategory.Other -> R.string.category_other
}
