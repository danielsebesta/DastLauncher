package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes

/**
 * The leading glyph of a [PopupRow]: a 24 dp outlined icon in `onSurfaceVariant`, centred in a [slot] as wide as
 * the icon beside it (a shortcut's 40 dp icon) so the labels of the rows in one card start on one line.
 */
@Composable
internal fun PopupRowIcon(
    imageVector: ImageVector,
    modifier: Modifier = Modifier,
    slot: Dp = Sizes.RowIcon,
) {
    Box(modifier.size(slot), contentAlignment = Alignment.Center) {
        Icon(
            imageVector = imageVector,
            contentDescription = null,
            modifier = Modifier.size(Sizes.RowIcon),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Preview
@Composable
private fun PopupRowIconPreview() {
    DastLauncherTheme {
        PopupRowIcon(imageVector = Icons.Outlined.Add, slot = Sizes.AppIcon)
    }
}
