package dev.sebesta.dastlauncher.data.icons

import android.graphics.Bitmap
import android.graphics.drawable.Drawable
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.shape.glyphSafeZoneFraction
import dev.sebesta.dastlauncher.data.icons.conversion.IconConversion
import dev.sebesta.dastlauncher.data.settings.IconTweaks

object ThemedIconGlyph {
    @Suppress("ReturnCount")
    fun of(drawable: Drawable, sizePx: Int, shape: AppIconShape, tweaks: IconTweaks): Bitmap? {
        if (sizePx <= 0) return null
        IconRenderer.renderMonochrome(drawable, sizePx, shape.glyphSafeZoneFraction())?.let { monochrome ->
            return monochrome.bitmap
        }
        if (!tweaks.deriveGlyph) return null
        val options = GlyphExtractionOptions.from(
            conversion = IconConversion.NEUTRAL,
            contrastPercent = IconTweakRenderer.resolvedContrastPercent(tweaks, IconConversion.NEUTRAL),
            safeZoneFraction = shape.glyphSafeZoneFraction(),
        )
        val foreground = IconRenderer.renderForeground(drawable, sizePx)
            ?.let { IconTweakRenderer.glyphFromForeground(it, options) }
        if (foreground != null && IconTweakRenderer.glyphIsUsable(foreground)) return foreground
        val composed = IconRenderer.render(drawable, IconMask.None, IconStyle.Colour, sizePx)
            ?.let { IconTweakRenderer.glyphOf(it.bitmap, options) }
        return composed?.takeIf { IconTweakRenderer.glyphIsUsable(it) }
            ?: IconRenderer.render(drawable, IconMask.None, IconStyle.Colour, sizePx)
                ?.let { IconTweakRenderer.tonalGlyphOf(it.bitmap, shape.glyphSafeZoneFraction()) }
    }
}
