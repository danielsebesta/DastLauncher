package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.feature.home.R

/**
 * The way into search without a gesture (gestures spec rule 36). It stands where the glance header's search button
 * will be, at the edge away from the thumb, until that header exists.
 */
@Composable
internal fun SearchButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    IconButton(onClick = onClick, modifier = modifier) {
        Icon(
            painter = painterResource(R.drawable.home_ic_search),
            contentDescription = stringResource(R.string.home_action_search),
            tint = onWallpaper(),
        )
    }
}

@Preview
@Composable
private fun SearchButtonPreview() {
    DastLauncherTheme { SearchButton(onClick = {}) }
}
