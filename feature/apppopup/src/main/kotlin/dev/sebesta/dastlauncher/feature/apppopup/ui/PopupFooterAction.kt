package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing

/** The popup's one way on to the full sheet: a tonal button across the card's foot, at least 48 dp tall. */
@Composable
internal fun PopupFooterAction(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FilledTonalButton(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .padding(start = Spacing.Large, top = Spacing.Small, end = Spacing.Large, bottom = Spacing.Large)
            .heightIn(min = Sizes.MinTouchTarget),
    ) {
        Icon(imageVector = Icons.Outlined.Tune, contentDescription = null)
        Text(text = text, modifier = Modifier.padding(start = Spacing.Small))
    }
}

@Preview(widthDp = 312)
@Composable
private fun PopupFooterActionPreview() {
    DastLauncherTheme {
        PopupFooterAction(text = "More options", onClick = {})
    }
}
