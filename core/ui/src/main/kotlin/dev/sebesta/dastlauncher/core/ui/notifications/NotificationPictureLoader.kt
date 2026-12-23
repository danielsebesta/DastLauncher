package dev.sebesta.dastlauncher.core.ui.notifications

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.ImageBitmap
import dev.sebesta.dastlauncher.core.model.NotificationPicture

interface NotificationPictureLoader {
    fun cached(picture: NotificationPicture, sizePx: Int): ImageBitmap?

    suspend fun load(picture: NotificationPicture, sizePx: Int): ImageBitmap?
}

val LocalNotificationPictureLoader = staticCompositionLocalOf<NotificationPictureLoader?> { null }
