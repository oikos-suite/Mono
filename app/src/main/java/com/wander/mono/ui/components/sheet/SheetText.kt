package com.wander.mono.ui.components.sheet

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wander.mono.R

/** A sheet's page: its parts one under the other, scrolling when they do not fit. */
@Composable
fun SheetColumn(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(bottom = 24.dp), content = content)
}

/**
 * What a sheet is about, at its head: an optional [leading] picture, its [title], an optional
 * [supporting] line under it and a small [badge] at the end.
 */
@Composable
fun SheetHeader(
    title: String,
    modifier: Modifier = Modifier,
    leading: (@Composable () -> Unit)? = null,
    supporting: (@Composable () -> Unit)? = null,
    badge: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier.fillMaxWidth().padding(start = SheetMargin, end = SheetMargin, bottom = 18.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        leading?.invoke()
        Column(Modifier.weight(1f)) {
            Text(
                title,
                style = sheetTitleStyle(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.semantics { heading() },
            )
            supporting?.invoke()
        }
        badge?.invoke()
    }
}

/** The title of a sheet that asks or lists something, with a line [about] it; [onBack] on a page under another. */
@Composable
fun SheetTitle(title: String, about: String? = null, onBack: (() -> Unit)? = null) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(horizontal = SheetMargin),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            IconButton(onBack, Modifier.offset(x = -BACK_INSET)) {
                Icon(painterResource(R.drawable.sym_arrow_back), stringResource(R.string.action_back))
            }
        }
        Text(
            title,
            style = sheetTitleStyle(),
            modifier = Modifier
                .then(if (onBack == null) Modifier else Modifier.offset(x = -BACK_INSET))
                .semantics { heading() },
        )
    }
    if (about != null) SheetAbout(about)
}

/** A few words of explanation, in a sheet's margins. */
@Composable
fun SheetAbout(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = SheetMargin, end = SheetMargin, bottom = 16.dp),
    )
}

/** A symbol on the accent over the title of a sheet that asks for something. */
@Composable
fun SheetMark(@DrawableRes symbol: Int) {
    Box(
        Modifier
            .padding(start = SheetMargin, bottom = 10.dp)
            .size(56.dp)
            .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(painterResource(symbol), null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
    }
}

@Composable
private fun sheetTitleStyle(): TextStyle =
    MaterialTheme.typography.headlineSmall.copy(fontSize = 24.sp, lineHeight = 32.sp, fontWeight = FontWeight.SemiBold)

/** The margin a sheet's text and controls keep on both sides. */
internal val SheetMargin = 24.dp

/** The back button's own inset, so its arrow stands on the margin. */
private val BACK_INSET = 12.dp
