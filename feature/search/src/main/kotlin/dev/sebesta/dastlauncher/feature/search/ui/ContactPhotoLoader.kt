package dev.sebesta.dastlauncher.feature.search.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.runtime.Immutable
import coil3.ImageLoader
import coil3.asImage
import coil3.decode.DataSource
import coil3.fetch.FetchResult
import coil3.fetch.Fetcher
import coil3.fetch.ImageFetchResult
import coil3.key.Keyer
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.Options
import coil3.size.Precision
import coil3.size.pxOrElse
import dev.sebesta.dastlauncher.data.icons.createSharedImageLoader
import dev.sebesta.dastlauncher.data.search.ContactPhotoOpener
import kotlinx.coroutines.CoroutineDispatcher
import java.io.IOException

/**
 * Loads contact photos off the main thread into an in-memory-only Coil [ImageLoader] keyed by lookup URI and photo
 * id.
 *
 * Uses [createSharedImageLoader] with disk caching disabled so contact photos never touch storage (search rule 72).
 */
internal interface ContactPhotoLoader {
    val imageLoader: ImageLoader?

    fun imageRequest(
        context: Context,
        lookupUri: String,
        photoUri: String,
        photoId: String?,
        sizePx: Int,
    ): ImageRequest?

    companion object {
        val NoOp: ContactPhotoLoader = object : ContactPhotoLoader {
            override val imageLoader: ImageLoader? = null

            override fun imageRequest(
                context: Context,
                lookupUri: String,
                photoUri: String,
                photoId: String?,
                sizePx: Int,
            ): ImageRequest? = null
        }

        fun create(
            context: Context,
            photoOpener: ContactPhotoOpener,
            dispatcher: CoroutineDispatcher,
            hasPermission: () -> Boolean = { true },
        ): ContactPhotoLoader = RealContactPhotoLoader(context, photoOpener, dispatcher, hasPermission)
    }
}

private class RealContactPhotoLoader(
    context: Context,
    photoOpener: ContactPhotoOpener,
    dispatcher: CoroutineDispatcher,
    private val hasPermission: () -> Boolean,
) : ContactPhotoLoader {
    override val imageLoader: ImageLoader = createSharedImageLoader(context, dispatcher)
        .newBuilder()
        .components {
            add(ContactPhotoKeyer())
            add(ContactPhotoFetcherFactory(photoOpener, hasPermission))
        }
        .build()

    override fun imageRequest(
        context: Context,
        lookupUri: String,
        photoUri: String,
        photoId: String?,
        sizePx: Int,
    ): ImageRequest {
        val memoryPolicy = if (hasPermission()) CachePolicy.ENABLED else CachePolicy.DISABLED
        return ImageRequest.Builder(context)
            .data(ContactPhotoRequest(lookupUri = lookupUri, photoUri = photoUri, photoId = photoId))
            .memoryCacheKey(contactPhotoCacheKey(lookupUri, photoId))
            .memoryCachePolicy(memoryPolicy)
            .diskCachePolicy(CachePolicy.DISABLED)
            .precision(Precision.INEXACT)
            .size(sizePx, sizePx)
            .build()
    }
}

@Immutable
internal data class ContactPhotoRequest(
    val lookupUri: String,
    val photoUri: String,
    val photoId: String?,
) {
    /** Contact URIs and photo ids never appear in logs or exception messages (search spec rule 72). */
    override fun toString(): String = "ContactPhotoRequest(redacted)"
}

internal class ContactPhotoKeyer : Keyer<ContactPhotoRequest> {
    override fun key(data: ContactPhotoRequest, options: Options): String =
        contactPhotoCacheKey(data.lookupUri, data.photoId)
}

internal fun contactPhotoCacheKey(lookupUri: String, photoId: String?): String =
    "contact:$lookupUri#${photoId.orEmpty()}"

private class ContactPhotoFetcherFactory(
    private val photoOpener: ContactPhotoOpener,
    private val hasPermission: () -> Boolean,
) : Fetcher.Factory<ContactPhotoRequest> {
    override fun create(data: ContactPhotoRequest, options: Options, imageLoader: ImageLoader): Fetcher =
        ContactPhotoFetcher(data, options, photoOpener, hasPermission)
}

private class ContactPhotoFetcher(
    private val data: ContactPhotoRequest,
    private val options: Options,
    private val photoOpener: ContactPhotoOpener,
    private val hasPermission: () -> Boolean,
) : Fetcher {
    override suspend fun fetch(): FetchResult? {
        if (!hasPermission()) return null
        val bytes = readBytes()
        val decoded = if (bytes != null && bytes.isNotEmpty()) decodeSampledBitmap(bytes, options) else null
        return decoded?.let {
            ImageFetchResult(
                image = it.bitmap.asImage(),
                isSampled = it.isSampled,
                dataSource = DataSource.DISK,
            )
        }
    }

    private fun readBytes(): ByteArray? = try {
        // Bounded: a full-size contact photo is read only up to the cap, never whole into memory.
        photoOpener.open(data.photoUri)?.use { stream ->
            val buffer = ByteArray(MAX_PHOTO_BYTES + 1)
            var read = 0
            while (read < buffer.size) {
                val count = stream.read(buffer, read, buffer.size - read)
                if (count < 0) break
                read += count
            }
            if (read > MAX_PHOTO_BYTES) null else buffer.copyOf(read)
        }
    } catch (_: IOException) {
        null
    }

    private companion object {
        const val MAX_PHOTO_BYTES = 2 * 1024 * 1024
    }
}

private class DecodedBitmap(val bitmap: Bitmap, val isSampled: Boolean)

private fun decodeSampledBitmap(bytes: ByteArray, options: Options): DecodedBitmap? {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
    val targetWidth = options.size.width.pxOrElse { bounds.outWidth }.coerceAtLeast(1)
    val targetHeight = options.size.height.pxOrElse { bounds.outHeight }.coerceAtLeast(1)
    val sampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight, targetWidth, targetHeight)
    val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }
    val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, decodeOptions) ?: return null
    return DecodedBitmap(bitmap = bitmap, isSampled = sampleSize > 1)
}

private fun calculateInSampleSize(width: Int, height: Int, reqWidth: Int, reqHeight: Int): Int {
    var inSampleSize = 1
    if (height > reqHeight || width > reqWidth) {
        val halfHeight = height / 2
        val halfWidth = width / 2
        while (halfHeight / inSampleSize >= reqHeight && halfWidth / inSampleSize >= reqWidth) {
            inSampleSize *= 2
        }
    }
    return inSampleSize
}
