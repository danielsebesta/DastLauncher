package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.NotificationPreviewLine
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.ui.notifications.NotificationPreviewAvatar
import dev.sebesta.dastlauncher.data.notifications.RowNotificationPreview
import dev.sebesta.dastlauncher.feature.home.R

@Composable
internal fun AppRowPreview(preview: RowNotificationPreview, modifier: Modifier = Modifier) {
    NotificationPreviewLine(
        title = preview.title,
        text = if (preview.own) stringResource(R.string.home_preview_own_message, preview.text) else preview.text,
        unread = true,
        modifier = modifier,
        avatar = preview.avatar?.let { picture -> { NotificationPreviewAvatar(picture, preview.title) } },
    )
}

@Preview
@Composable
private fun AppRowPreviewPreview() {
    DastLauncherTheme {
        AppRowPreview(RowNotificationPreview("a", "See you at seven", postedAtMillis = 0, title = "Alice"))
    }
}
