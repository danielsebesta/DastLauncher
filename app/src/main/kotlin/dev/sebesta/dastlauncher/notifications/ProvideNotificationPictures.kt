package dev.sebesta.dastlauncher.notifications

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import dev.sebesta.dastlauncher.core.ui.notifications.LocalNotificationPictureLoader

@Composable
fun ProvideNotificationPictures(
    pictures: NotificationPicturesViewModel = hiltViewModel(),
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalNotificationPictureLoader provides pictures, content = content)
}
