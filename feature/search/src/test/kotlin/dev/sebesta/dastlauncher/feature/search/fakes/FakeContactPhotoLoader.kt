package dev.sebesta.dastlauncher.feature.search.fakes

import android.content.Context
import coil3.ImageLoader
import coil3.request.ImageRequest
import dev.sebesta.dastlauncher.feature.search.ui.ContactPhotoLoader

internal object FakeContactPhotoLoader : ContactPhotoLoader {
    override val imageLoader: ImageLoader? = null

    override fun imageRequest(
        context: Context,
        lookupUri: String,
        photoUri: String,
        photoId: String?,
        sizePx: Int,
    ): ImageRequest? = null
}
