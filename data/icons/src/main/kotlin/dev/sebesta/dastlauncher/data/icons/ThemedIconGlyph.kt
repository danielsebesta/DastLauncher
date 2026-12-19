package dev.sebesta.dastlauncher.data.icons

import android.graphics.Bitmap
import android.graphics.drawable.Drawable
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.shape.glyphSafeZoneFraction
import dev.sebesta.dastlauncher.data.icons.conversion.IconConversion
import dev.sebesta.dastlauncher.data.settings.IconTweaks

/**
 * The themed glyph of an icon that did not come through the app icon pipeline: a listed shortcut's
 * (a PWA's) own icon, which the system hands over as one drawable with no entry to resolve a pack,
 * a choice or a category for. The rules are the app rules, so a PWA row and an app row read as one
 * list (customisation spec rules 20 and 21):
 *
 * - an adaptive icon's monochrome layer is the glyph, as for an app;
 * - without one, a glyph is cut out of the colour icon only when the person asked for derived
 *   glyphs, through the same extraction, optical normalisation and shape safe zone apps get;
 * - otherwise there is no glyph and the caller draws the colour icon. A colour icon is never
 *   tinted as if it were monochrome, and an extraction that reads as a solid block or as nothing
 *   falls back to colour rather than to a letter: the PWA's own picture is its identity.
 *
 * The result is a white alpha mask the screen tints on the themed plate. Nothing is cached here;
 * the caller owns the cache and its invalidation, because only it knows when the shortcut changed.
 */
object ThemedIconGlyph {
    /**
     * The glyph for [drawable] at [sizePx] in [shape], or null when the colour icon stands.
     * Runs extraction on the caller's thread; call it off the main thread.
     */
    @Suppress("ReturnCount")
    fun of(drawable: Drawable, sizePx: Int, shape: AppIconShape, tweaks: IconTweaks): Bitmap? {
        if (sizePx <= 0) return null
        IconRenderer.render(drawable, IconMask.None, IconStyle.Monochrome, sizePx)?.let { monochrome ->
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
    }
}
