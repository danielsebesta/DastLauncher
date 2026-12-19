package dev.sebesta.dastlauncher.core.ui.notifications

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.Backdrop
import dev.sebesta.dastlauncher.core.designsystem.component.InlineBanner
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.ui.R

@Composable
fun NotificationAccessCard(
    onAllow: () -> Unit,
    onNotNow: () -> Unit,
    modifier: Modifier = Modifier,
    backdrop: Backdrop = Backdrop.Surface,
) {
    InlineBanner(
        message = stringResource(R.string.ui_notification_access_card),
        confirmLabel = stringResource(R.string.ui_notification_access_allow),
        onConfirm = onAllow,
        dismissLabel = stringResource(R.string.ui_notification_access_not_now),
        onDismiss = onNotNow,
        modifier = modifier,
        backdrop = backdrop,
    )
}

@Preview(widthDp = 360)
@Composable
private fun NotificationAccessCardPreview() {
    DastLauncherTheme {
        NotificationAccessCard(onAllow = {}, onNotNow = {})
    }
}

@Preview(widthDp = 360)
@Composable
private fun NotificationAccessCardOnWallpaperPreview() {
    DastLauncherTheme {
        NotificationAccessCard(onAllow = {}, onNotNow = {}, backdrop = Backdrop.Wallpaper)
    }
}
