package dev.sebesta.dastlauncher.feature.widgets.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.Backdrop
import dev.sebesta.dastlauncher.core.designsystem.component.InlineBanner
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.widgets.R

/** Where a widget would be when it is gone ("Widget unavailable") or failed to build ("Widget couldn't load"). */
@Composable
internal fun WidgetStatusCard(
    message: String,
    actionLabel: String,
    onAction: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    InlineBanner(
        message = message,
        confirmLabel = actionLabel,
        onConfirm = onAction,
        dismissLabel = stringResource(R.string.widgets_action_remove),
        onDismiss = onRemove,
        modifier = modifier.padding(vertical = Spacing.Small),
        backdrop = Backdrop.Wallpaper,
    )
}

@Preview(widthDp = 360)
@Composable
private fun WidgetStatusCardPreview() {
    DastLauncherTheme {
        WidgetStatusCard(
            message = stringResource(R.string.widgets_could_not_load),
            actionLabel = stringResource(R.string.widgets_reload),
            onAction = {},
            onRemove = {},
        )
    }
}
