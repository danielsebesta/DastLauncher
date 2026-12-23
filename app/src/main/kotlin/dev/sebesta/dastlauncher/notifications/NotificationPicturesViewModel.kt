package dev.sebesta.dastlauncher.notifications

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.sebesta.dastlauncher.core.model.NotificationPicture
import dev.sebesta.dastlauncher.core.ui.notifications.NotificationPictureLoader
import dev.sebesta.dastlauncher.data.notifications.NotificationPictures
import javax.inject.Inject

@HiltViewModel
class NotificationPicturesViewModel @Inject constructor(private val pictures: NotificationPictures) :
    ViewModel(),
    NotificationPictureLoader {
    override fun cached(picture: NotificationPicture, sizePx: Int): ImageBitmap? =
        pictures.cached(picture, sizePx)?.asImageBitmap()

    override suspend fun load(picture: NotificationPicture, sizePx: Int): ImageBitmap? =
        pictures.load(picture, sizePx)?.asImageBitmap()
}
