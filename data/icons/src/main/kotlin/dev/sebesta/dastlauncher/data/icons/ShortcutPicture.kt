package dev.sebesta.dastlauncher.data.icons

import android.graphics.Bitmap
import android.graphics.drawable.Drawable
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.data.settings.IconTweaks

class ShortcutPicture private constructor(
    val bitmap: Bitmap,
    val themed: Boolean,
    val needsPlate: Boolean,
) {
    companion object {
        fun of(
            drawable: Drawable,
            sizePx: Int,
            shape: AppIconShape,
            tweaks: IconTweaks,
            ownColours: Boolean,
        ): ShortcutPicture? {
            if (sizePx <= 0) return null
            if (!ownColours) {
                ThemedIconGlyph.of(drawable, sizePx, shape, tweaks)?.let { glyph ->
                    return ShortcutPicture(glyph, themed = true, needsPlate = false)
                }
            }
            val mask = if (shape == AppIconShape.System) IconMask.System else IconMask.None
            val icon = IconRenderer.render(drawable, mask, IconStyle.Colour, sizePx, shape) ?: return null
            val coloured = if (IconTweakRenderer.changesColour(tweaks)) {
                IconTweakRenderer.recolour(icon.bitmap, tweaks)
            } else {
                icon.bitmap
            }
            return ShortcutPicture(coloured, themed = false, needsPlate = icon.kind == AppIconKind.Legacy)
        }
    }
}
