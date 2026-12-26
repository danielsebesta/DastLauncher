package dev.sebesta.dastlauncher.data.icons

import android.graphics.Bitmap
import android.graphics.drawable.Drawable
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.data.settings.IconTweaks

class ShortcutPicture private constructor(
    val bitmap: Bitmap,
    val themed: Boolean,
    val needsPlate: Boolean,
    val maskable: Boolean,
) {
    companion object {
        fun of(
            drawable: Drawable,
            maskable: Boolean,
            sizePx: Int,
            shape: AppIconShape,
            tweaks: IconTweaks,
            ownColours: Boolean,
        ): ShortcutPicture? {
            if (sizePx <= 0) return null
            val glyph = if (ownColours) null else ThemedIconGlyph.of(drawable, sizePx, shape, tweaks)
            return when {
                glyph != null -> ShortcutPicture(glyph, themed = true, needsPlate = false, maskable = false)

                maskable -> MaskableIconRenderer.render(drawable, sizePx)?.let { fullBleed ->
                    ShortcutPicture(coloured(fullBleed, tweaks), themed = false, needsPlate = false, maskable = true)
                }

                else -> IconRenderer.render(drawable, IconMask.None, IconStyle.Colour, sizePx)?.let { icon ->
                    ShortcutPicture(
                        bitmap = coloured(icon.bitmap, tweaks),
                        themed = false,
                        needsPlate = icon.kind == AppIconKind.Legacy,
                        maskable = false,
                    )
                }
            }
        }

        private fun coloured(bitmap: Bitmap, tweaks: IconTweaks): Bitmap =
            if (IconTweakRenderer.changesColour(tweaks)) IconTweakRenderer.recolour(bitmap, tweaks) else bitmap
    }
}
