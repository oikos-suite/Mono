package com.wander.mono.ui.home

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.wander.mono.R
import com.wander.mono.ui.theme.secondaryTextColor

/** Home with no favourite yet (spec 4.5): what home is for and the way to fill it, in the thumb zone. */
@Composable
fun EmptyHome(onChooseFavorites: () -> Unit, modifier: Modifier = Modifier) {
    val typography = MaterialTheme.typography
    val height = ButtonDefaults.MediumContainerHeight
    // As far in as the clock, so home's two corners still line up.
    Column(modifier.padding(horizontal = FavoriteRowInset, vertical = 8.dp)) {
        Text(stringResource(R.string.home_empty_title), style = typography.headlineLarge.onWallpaper())
        Spacer(Modifier.height(8.dp))
        Text(
            stringResource(R.string.home_empty_body),
            style = typography.bodyLarge.onWallpaper(),
            color = secondaryTextColor(),
        )
        Spacer(Modifier.height(20.dp))
        Button(
            onClick = onChooseFavorites,
            shapes = ButtonDefaults.shapesFor(height),
            modifier = Modifier.heightIn(height),
            contentPadding = ButtonDefaults.contentPaddingFor(height),
        ) { Text(stringResource(R.string.home_empty_choose), style = ButtonDefaults.textStyleFor(height)) }
    }
}
