package dev.sebesta.dastlauncher.data.icons

import android.content.Context
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.icons.symbols.IconGlyphTintPalette

internal const val REVISION_KEY = "iconRevision"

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
