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

/** Sets how adaptive layers are cut. The default is [IconMask.None]: the design system clips the icon itself. */
fun ImageRequest.Builder.iconMask(mask: IconMask): ImageRequest.Builder = apply { extras[maskKey] = mask }

/** Sets which picture of the app to load. The default is [IconStyle.Colour]. */
fun ImageRequest.Builder.iconStyle(style: IconStyle): ImageRequest.Builder = apply { extras[styleKey] = style }

/** Sets the tint colours bundled glyphs (symbols, monograms) are drawn with. The default is untinted black. */
fun ImageRequest.Builder.iconGlyphTintPalette(palette: IconGlyphTintPalette): ImageRequest.Builder =
    apply { extras[glyphTintPaletteKey] = palette }

/** Sets the shape pack adaptive icons are clipped to when it is not [AppIconShape.System]. */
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
