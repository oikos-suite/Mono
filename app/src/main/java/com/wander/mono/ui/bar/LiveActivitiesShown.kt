package com.wander.mono.ui.bar

import com.wander.mono.core.notifications.LiveActivity
import com.wander.mono.core.notifications.LiveActivityKind
import com.wander.mono.data.LiveRowRef
import com.wander.mono.data.rowKind

/** The activities whose kind is switched on in settings and which the user did not switch off for their app. */
internal fun liveActivitiesShown(
    all: List<LiveActivity>,
    hidden: Set<LiveRowRef>,
    kinds: Set<LiveActivityKind>,
): List<LiveActivity> = all.filter { activity ->
    activity.kind in kinds && hidden.none { ref ->
        ref.kind == activity.kind.rowKind &&
            ref.app.packageName == activity.owner.packageName &&
            ref.app.userSerial == activity.owner.userSerial
    }
}
