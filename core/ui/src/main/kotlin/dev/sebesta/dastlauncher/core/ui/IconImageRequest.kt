package dev.sebesta.dastlauncher.core.ui

import android.content.Context
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import dev.sebesta.dastlauncher.core.model.AppEntryId

private const val REVISION_KEY = "iconRevision"

/**
 * The Coil request for one icon. The revision is part of the memory-cache key, so an icon that is asked for again after
 * it was forgotten is not served from the cache as it was.
 *
 * An icon of [privateProfileSerial] is asked for with the memory cache off, so the picture of a private app is never
 * kept once its row is gone (app index spec rule 63).
 */
internal fun iconImageRequest(
    context: Context,
    id: AppEntryId,
    revision: Int,
    privateProfileSerial: Long?,
): ImageRequest {
    val builder = ImageRequest.Builder(context)
        .data(id)
        .memoryCacheKeyExtra(REVISION_KEY, revision.toString())
    if (id.profileSerial == privateProfileSerial) {
        builder.memoryCachePolicy(CachePolicy.DISABLED)
    }
    return builder.build()
}
