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
import dev.sebesta.dastlauncher.feature.home.R
import dev.sebesta.dastlauncher.feature.home.data.ThumbSide

/**
 * The first row of the private space at the end of the list: its name and the Lock or Unlock button (app index spec
 * rule 49). While the space is locked this is all that shows of it.
 *
 * @param onLockChange called with the state the user asks for: true locks, false unlocks.
 */
@Composable
internal fun PrivateSpaceHeader(
    isLocked: Boolean,
    thumbSide: ThumbSide,
    alpha: () -> Float,
    onLockChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val onThumbRight = thumbSide == ThumbSide.Right
    val title: @Composable () -> Unit = {
        Text(
            text = stringResource(R.string.home_private_title),
            style = MaterialTheme.typography.titleLarge,
            color = onWallpaper(),
            textAlign = if (onThumbRight) TextAlign.Right else TextAlign.Left,
            modifier = Modifier.semantics { heading() },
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
            .heightIn(min = HomeTokens.RowMinHeight)
            .graphicsLayer { this.alpha = alpha() }
            .padding(horizontal = HomeTokens.RowHorizontalPadding, vertical = HomeTokens.RowVerticalPadding),
        horizontalArrangement = if (onThumbRight) Arrangement.Absolute.Right else Arrangement.Absolute.Left,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onThumbRight) {
            button()
            title()
        } else {
            title()
            button()
        }
    }
}

@Preview(widthDp = 360)
@Composable
private fun PrivateSpaceHeaderLockedPreview() {
    DastLauncherTheme {
        PrivateSpaceHeader(isLocked = true, ThumbSide.Right, alpha = { 1f }, onLockChange = {})
    }
}

@Preview(widthDp = 360)
@Composable
private fun PrivateSpaceHeaderUnlockedPreview() {
    DastLauncherTheme {
        PrivateSpaceHeader(isLocked = false, ThumbSide.Left, alpha = { 1f }, onLockChange = {})
    }
}
