package dev.sebesta.dastlauncher.data.notifications

import android.graphics.Bitmap
import dev.sebesta.dastlauncher.core.model.NotificationPicture

interface NotificationPictures {
    fun cached(picture: NotificationPicture, sizePx: Int): Bitmap?

    suspend fun load(picture: NotificationPicture, sizePx: Int): Bitmap?

    fun trimMemory(level: Int)
}
