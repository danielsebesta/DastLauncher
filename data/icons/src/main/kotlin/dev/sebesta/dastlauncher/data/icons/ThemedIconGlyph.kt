package dev.sebesta.dastlauncher.data.icons

import android.graphics.Bitmap
import android.graphics.drawable.Drawable
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.shape.glyphSafeZone
import dev.sebesta.dastlauncher.data.icons.conversion.IconConversion
import dev.sebesta.dastlauncher.data.settings.IconTweaks

object ThemedIconGlyph {
    fun of(drawable: Drawable, sizePx: Int, shape: AppIconShape, tweaks: IconTweaks): Bitmap? {
        val glyph = plainGlyph(drawable, sizePx, shape, tweaks) ?: return null
        val shown = if (tweaks.invert) {
            IconTweakRenderer.invertGlyph(glyph, IconConversion.NEUTRAL, shape.glyphSafeZone())
        } else {
            glyph
        }
        return shown.scaledTo(sizePx)
    }

    @Suppress("ReturnCount")
    private fun plainGlyph(drawable: Drawable, sizePx: Int, shape: AppIconShape, tweaks: IconTweaks): Bitmap? {
        if (sizePx <= 0) return null
        IconRenderer.renderMonochrome(drawable, sizePx, shape.glyphSafeZone())?.let { monochrome ->
            return monochrome.bitmap
        }
        val options = GlyphExtractionOptions.from(
            conversion = IconConversion.NEUTRAL,
            contrastPercent = IconTweakRenderer.resolvedContrastPercent(tweaks, IconConversion.NEUTRAL),
            safeZone = shape.glyphSafeZone(),
        )
        val foreground = IconRenderer.renderForeground(drawable, GLYPH_SOURCE_SIZE)
            ?.let { IconTweakRenderer.glyphFromForeground(it, options) }
        if (foreground != null && IconTweakRenderer.glyphIsUsable(foreground)) return foreground
        val composed = IconRenderer.render(drawable, IconMask.None, IconStyle.Colour, GLYPH_SOURCE_SIZE)
            ?.let { IconTweakRenderer.glyphOf(it.bitmap, options) }
        return composed?.takeIf { IconTweakRenderer.glyphIsUsable(it) }
            ?: IconRenderer.render(drawable, IconMask.None, IconStyle.Colour, GLYPH_SOURCE_SIZE)
                ?.let { IconTweakRenderer.tonalGlyphOf(it.bitmap, shape.glyphSafeZone()) }
    }
}
