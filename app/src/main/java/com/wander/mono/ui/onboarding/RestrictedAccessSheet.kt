package com.wander.mono.ui.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.wander.mono.R
import com.wander.mono.ui.components.sheet.MonoSheet
import com.wander.mono.ui.components.sheet.SheetButton
import com.wander.mono.ui.components.sheet.SheetButtons
import com.wander.mono.ui.components.sheet.SheetColumn
import com.wander.mono.ui.components.sheet.SheetTitle

/**
 * Android 13+ greys out the notification-access switch for apps installed outside a store session
 * (GrapheneOS does the same) until the user allows restricted settings from the app's info page: how to.
 */
@Composable
internal fun RestrictedAccessSheet(onDismiss: () -> Unit, onOpenAppInfo: () -> Unit) {
    MonoSheet(onDismiss) { dismiss ->
        SheetColumn {
            SheetTitle(
                stringResource(R.string.onboarding_restricted_heading),
                stringResource(R.string.onboarding_restricted_body),
            )
            Steps.forEachIndexed { index, step -> HelpStep(index + 1, stringResource(step)) }
            SheetButtons(
                SheetButton(stringResource(R.string.onboarding_restricted_action)) { dismiss(onOpenAppInfo) },
            )
        }
    }
}

@Composable
private fun HelpStep(number: Int, text: String) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = CardMargin, vertical = 8.dp).semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(32.dp).background(MaterialTheme.colorScheme.secondaryContainer, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                number.toString(),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
        }
        Text(text, style = MaterialTheme.typography.bodyLarge)
    }
}

private val Steps = listOf(
    R.string.onboarding_restricted_step1,
    R.string.onboarding_restricted_step2,
    R.string.onboarding_restricted_step3,
)
