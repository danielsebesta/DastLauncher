package dev.sebesta.dastlauncher.data.icons

import android.content.Context
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.icons.symbols.IconGlyphTintPalette

internal const val REVISION_KEY = "iconRevision"

/**
 * The Coil request for one icon. The revision is part of the memory-cache key, so an icon that is asked for again after
 * it was forgotten is not served from the cache as it was.
 *
 * [mask] says who cuts an adaptive icon: the platform with the device's mask, or the design system. [style] is the
 * effective picture to load; it is part of the cache key, so the colour and themed pictures never share an entry.
 *
 * An icon of [privateProfileSerial] is asked for with the memory cache off, so the picture of a private app is never
 * kept once its row is gone (app index spec rule 63).
 */
internal fun iconImageRequest(
    context: Context,
    id: AppEntryId,
    revision: Int,
    privateProfileSerial: Long?,
    mask: IconMask,
    style: IconStyle = IconStyle.Colour,
    glyphTintPalette: IconGlyphTintPalette = IconGlyphTintPalette.Untinted,
    appIconShape: AppIconShape = AppIconShape.System,
): ImageRequest {
    val builder = ImageRequest.Builder(context)
        .data(id)
        .iconMask(mask)
        .iconStyle(style)
        .iconGlyphTintPalette(glyphTintPalette)
        .appIconShape(appIconShape)
        .memoryCacheKeyExtra(REVISION_KEY, revision.toString())
    if (id.profileSerial == privateProfileSerial) {
        builder.memoryCachePolicy(CachePolicy.DISABLED)
    }
    return builder.build()
}
