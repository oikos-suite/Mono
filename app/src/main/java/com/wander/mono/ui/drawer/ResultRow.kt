package com.wander.mono.ui.drawer

import androidx.compose.runtime.Composable
import com.wander.mono.core.apps.LaunchableApp
import com.wander.mono.core.contacts.ContactReach
import com.wander.mono.ui.components.AppIcons

/** One search result as the row its kind has. */
@Composable
internal fun ResultRow(
    hit: SearchHit,
    icons: AppIcons,
    onLaunch: () -> Unit,
    onLongPress: (LaunchableApp) -> Unit,
    onReach: ((SearchHit.Person, ContactReach) -> Unit)?,
) {
    when (hit) {
        is SearchHit.App -> DrawerAppRow(
            hit.entry,
            icons,
            onLaunch,
            onLongPress = { onLongPress(hit.entry.app) },
            name = rememberHighlighted(hit.label, hit.matched),
        )
        is SearchHit.Shortcut -> ShortcutRow(hit, icons, onLaunch)
        is SearchHit.PrivateSpace -> PrivateSpaceRow(hit, icons, onOpen = onLaunch)
        is SearchHit.Calculation -> CalculationRow(hit, icons, onCopy = onLaunch)
        is SearchHit.Timer -> TimerRow(hit, icons, onSet = onLaunch)
        is SearchHit.Alarm -> AlarmRow(hit, icons, onSet = onLaunch)
        is SearchHit.Note -> NoteRow(hit, icons, onNote = onLaunch)
        is SearchHit.Dial -> DialRow(hit, icons, onDial = onLaunch)
        is SearchHit.Link -> LinkRow(hit, icons, onOpen = onLaunch)
        is SearchHit.ShareText -> ShareRow(hit, icons, onShare = onLaunch)
        is SearchHit.Person -> PersonRow(
            hit,
            icons,
            onOpen = onLaunch,
            onReach = onReach?.let { reach -> { how: ContactReach -> reach(hit, how) } },
        )
        is SearchHit.Notice -> NoticeRow(hit, icons, onOpen = onLaunch)
        is SearchHit.Track -> TrackRow(hit, icons, onPlay = onLaunch)
        is SearchHit.Setting -> SettingRow(hit, icons, onOpen = onLaunch)
        is SearchHit.Web -> WebRow(hit, icons, onSearch = onLaunch)
    }
}
