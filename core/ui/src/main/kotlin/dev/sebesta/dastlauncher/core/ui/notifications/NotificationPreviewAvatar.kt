package dev.sebesta.dastlauncher.core.ui.notifications

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.model.NotificationPicture

@Composable
fun NotificationPreviewAvatar(picture: NotificationPicture?, name: String, modifier: Modifier = Modifier) {
    NotificationAvatar(
        picture = picture,
        name = name,
        modifier = modifier,
        size = Sizes.NotificationAvatarSmall * LocalDensity.current.fontScale,
    )
}

@Preview
@Composable
private fun NotificationPreviewAvatarPreview() {
    DastLauncherTheme { NotificationPreviewAvatar(picture = null, name = "Alice Novak") }
}
