package com.wander.mono.ui.sheet

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.wander.mono.R
import com.wander.mono.ui.bar.BarButtonViewModel
import com.wander.mono.ui.components.AppIcon
import com.wander.mono.ui.components.AppIcons
import com.wander.mono.ui.components.sheet.MonoSheet
import com.wander.mono.ui.components.sheet.SheetChoice
import com.wander.mono.ui.components.sheet.SheetColumn
import com.wander.mono.ui.components.sheet.SheetTitle

/**
 * What the bar's round button opens, from a long press on it: search, one of the favourites, or any
 * other app, picked in the drawer ([onPickOther]).
 */
@Composable
fun BarButtonSheet(
    icons: AppIcons,
    onDismiss: () -> Unit,
    onPickOther: () -> Unit,
    button: BarButtonViewModel = viewModel(),
) {
    val chosen by button.app.collectAsStateWithLifecycle()
    val offered by button.offered.collectAsStateWithLifecycle()
    MonoSheet(onDismissRequest = onDismiss) { dismiss ->
        SheetColumn {
            SheetTitle(stringResource(R.string.bar_button_title), stringResource(R.string.bar_button_about))
            SheetChoice(
                stringResource(R.string.action_search),
                chosen = chosen == null,
                leading = { ChoiceSymbol(R.drawable.sym_search) },
            ) { dismiss(button::useSearch) }
            offered.forEach { app ->
                SheetChoice(
                    app.label,
                    chosen = app.key == chosen?.key,
                    leading = { AppIcon(app.key, icons, size = CHOICE_ICON) },
                ) { dismiss { button.choose(app.key) } }
            }
            SheetChoice(
                stringResource(R.string.bar_button_other),
                chosen = false,
                leading = { ChoiceSymbol(R.drawable.sym_apps) },
            ) { dismiss(onPickOther) }
        }
    }
}

/** A symbol where the other choices have their app's icon. */
@Composable
private fun ChoiceSymbol(@DrawableRes symbol: Int) {
    Box(
        Modifier.size(CHOICE_ICON).background(MaterialTheme.colorScheme.secondaryContainer, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(painterResource(symbol), null, Modifier.size(20.dp), MaterialTheme.colorScheme.onSecondaryContainer)
    }
}

private val CHOICE_ICON = 36.dp
