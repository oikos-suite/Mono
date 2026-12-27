package com.wander.mono.ui.edit

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.wander.mono.R
import com.wander.mono.data.LiveRowRef
import com.wander.mono.ui.components.AppBadge
import com.wander.mono.ui.components.AppIcon
import com.wander.mono.ui.components.AppIcons
import com.wander.mono.ui.components.AppLabel
import com.wander.mono.ui.components.SegmentGap
import com.wander.mono.ui.home.FavoriteRowInset
import com.wander.mono.ui.home.HomeRow

/**
 * A favourite in edit mode (spec 4.6): its icon (none in text-only mode) and name, the way off home and the
 * grip it is dragged by, then one switch per live row the app has right now. The switches ride with
 * their app: while [lifted] the whole item rises, the favourite's card gaining a shadow and a brighter
 * container.
 */
@Composable
internal fun EditFavoriteRow(
    row: HomeRow.App,
    icons: AppIcons,
    toggles: List<LiveRowToggle>,
    lifted: Boolean,
    place: EditPlace,
    onRemove: () -> Unit,
    onSetLiveRow: (LiveRowRef, Boolean) -> Unit,
    handle: Modifier,
    modifier: Modifier = Modifier,
) {
    val lift = animateLift(lifted)
    Column(
        modifier
            .fillMaxWidth()
            .padding(bottom = SegmentGap)
            .liftScale(lift),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .editCard(lift, EditPlace(place.first, place.last && toggles.isEmpty()))
                .padding(start = FavoriteRowInset, end = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // The icon home shows, so the row is recognised at a look while moving it.
            AppIcon(row.app.key, icons, size = EDIT_ICON_SIZE)
            AppLabel(
                app = row.app,
                badge = AppBadge.None,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Medium),
                modifier = Modifier.weight(1f),
            )
            Row {
                IconButton(onClick = onRemove) {
                    Icon(
                        painterResource(R.drawable.sym_close),
                        contentDescription = stringResource(R.string.edit_remove),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                DragHandle(handle)
            }
        }
        // A live row becoming available slides its switch in. Only this part resizes: the
        // size animation clips, and the card above draws its lift shadow past its bounds.
        Column(Modifier.animateContentSize(MaterialTheme.motionScheme.defaultSpatialSpec())) {
            toggles.forEachIndexed { index, toggle ->
                LiveRowPlaceholder(
                    toggle,
                    place = EditPlace(first = false, last = place.last && index == toggles.lastIndex),
                    onSetLiveRow,
                    Modifier.padding(top = SegmentGap),
                )
            }
        }
    }
}

/** Smaller than home's icon: the card also holds two buttons. */
private val EDIT_ICON_SIZE = 36.dp
