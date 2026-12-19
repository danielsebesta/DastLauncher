package dev.sebesta.dastlauncher.data.icons

import coil3.Extras
import coil3.getExtra
import coil3.request.ImageRequest
import coil3.request.Options
import coil3.size.pxOrElse
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.icons.symbols.IconGlyphTintPalette

internal val maskKey = Extras.Key(default = IconMask.None)
internal val styleKey = Extras.Key(default = IconStyle.Colour)
internal val glyphTintPaletteKey = Extras.Key(default = IconGlyphTintPalette.Untinted)
internal val appIconShapeKey = Extras.Key(default = AppIconShape.System)

fun ImageRequest.Builder.iconMask(mask: IconMask): ImageRequest.Builder = apply { extras[maskKey] = mask }

fun ImageRequest.Builder.iconStyle(style: IconStyle): ImageRequest.Builder = apply { extras[styleKey] = style }

fun ImageRequest.Builder.iconGlyphTintPalette(palette: IconGlyphTintPalette): ImageRequest.Builder =
    apply { extras[glyphTintPaletteKey] = palette }

fun ImageRequest.Builder.appIconShape(shape: AppIconShape): ImageRequest.Builder =
    apply { extras[appIconShapeKey] = shape }

internal fun Options.toIconRequest(id: AppEntryId, defaultSizePx: Int): IconRequest = IconRequest(
    id = id,
    mask = getExtra(maskKey),
    style = getExtra(styleKey),
    sizePx = size.width.pxOrElse { defaultSizePx }.coerceIn(1, IconRequest.MAX_SIZE_PX),
    glyphTintPalette = getExtra(glyphTintPaletteKey),
    appIconShape = getExtra(appIconShapeKey),
)
