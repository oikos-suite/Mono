package com.wander.mono.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.wander.mono.R

/**
 * What Mono can see: first that it has no internet permission, then every access it may hold,
 * what it is used for and whether it is allowed now. Read-only: a tap opens Android's own page for
 * that access, where the user changes it.
 */
@Composable
fun PrivacySection(privacy: PrivacyViewModel = viewModel()) {
    val accesses by privacy.accesses.collectAsStateWithLifecycle()
    LifecycleStartEffect(privacy) {
        privacy.recheck()
        onStopOrDispose {}
    }
    Column {
        NoInternetCard()
        SettingsGroup(R.string.privacy_title) {
            accesses.forEach { state ->
                ActionRow(
                    title = state.access.title,
                    summary = state.access.use,
                    icon = state.access.icon,
                    value = stringResource(
                        if (state.granted) R.string.privacy_state_allowed else R.string.privacy_state_off,
                    ),
                    onClick = { privacy.open(state.access) },
                )
            }
        }
    }
}

/** The one promise everything else on the page rests on. */
@Composable
private fun NoInternetCard() {
    val ink = MaterialTheme.colorScheme.onPrimaryContainer
    Column(
        Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.shapes.extraLarge)
            .padding(horizontal = 20.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(painterResource(R.drawable.sym_wifi_off), contentDescription = null, tint = ink)
        Text(
            stringResource(R.string.privacy_no_internet),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.SemiBold,
            color = ink,
            modifier = Modifier.padding(top = 10.dp),
        )
        Text(stringResource(R.string.privacy_no_internet_body), style = MaterialTheme.typography.bodyLarge, color = ink)
    }
}
