package dev.sebesta.dastlauncher.data.notifications

import android.graphics.Bitmap
import dev.sebesta.dastlauncher.core.common.IoDispatcher
import dev.sebesta.dastlauncher.core.model.NotificationPicture
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class ListenerNotificationPictures @Inject constructor(
    private val handlers: NotificationIntentHandlerRegistration,
    private val cache: NotificationPictureCache,
    private val decoder: NotificationPictureDecoder,
    @IoDispatcher dispatcher: CoroutineDispatcher,
) : NotificationPictures {
    private val decoding = dispatcher.limitedParallelism(PARALLEL_DECODES)

    override fun cached(picture: NotificationPicture, sizePx: Int): Bitmap? = cache.get(picture, sizePx)

    override suspend fun load(picture: NotificationPicture, sizePx: Int): Bitmap? =
        cached(picture, sizePx) ?: withContext(decoding) {
            cached(picture, sizePx) ?: read(picture, sizePx)?.also { cache.put(picture, sizePx, it) }
        }

    override fun trimMemory(level: Int) = cache.trimMemory(level)

    private fun read(picture: NotificationPicture, sizePx: Int): Bitmap? {
        val notification = handlers.current()?.active(picture.notificationKey) ?: return null
        return NotificationPictureFinder.find(notification, picture)?.let { decoder.decode(it, sizePx) }
    }

    private companion object {
        const val PARALLEL_DECODES = 2
    }
}
