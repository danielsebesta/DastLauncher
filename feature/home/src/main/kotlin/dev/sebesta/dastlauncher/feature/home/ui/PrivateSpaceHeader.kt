package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.onWallpaperScrim
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.feature.home.R

/**
 * The first row of the private space at the end of the list: its name and the Lock or Unlock button (app index spec
 * rule 49). While the space is locked this is all that shows of it.
 *
 * @param onLockChange called with the state the user asks for: true locks, false unlocks.
 */
@Composable
internal fun PrivateSpaceHeader(
    isLocked: Boolean,
    alpha: () -> Float,
    onLockChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val title: @Composable () -> Unit = {
        Text(
            text = stringResource(R.string.home_private_title),
            style = MaterialTheme.typography.titleLarge,
            color = DastTheme.onWallpaperColors.onWallpaper,
            textAlign = TextAlign.Start,
            modifier = Modifier.onWallpaperScrim().semantics { heading() },
        )
    }
    val button: @Composable () -> Unit = {
        TextButton(onClick = { onLockChange(!isLocked) }) {
            Text(stringResource(if (isLocked) R.string.home_private_unlock else R.string.home_private_lock))
        }
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = Sizes.HomeRowMinHeight)
            .graphicsLayer { this.alpha = alpha() }
            .padding(vertical = HomeTokens.RowVerticalPadding),
        horizontalArrangement = Arrangement.Absolute.Left,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        title()
        button()
    }
}

@Preview(widthDp = 360)
@Composable
private fun PrivateSpaceHeaderLockedPreview() {
    DastLauncherTheme {
        PrivateSpaceHeader(isLocked = true, alpha = { 1f }, onLockChange = {})
    }
}

@Preview(widthDp = 360)
@Composable
private fun PrivateSpaceHeaderUnlockedPreview() {
    DastLauncherTheme {
        PrivateSpaceHeader(isLocked = false, alpha = { 1f }, onLockChange = {})
    }
}
