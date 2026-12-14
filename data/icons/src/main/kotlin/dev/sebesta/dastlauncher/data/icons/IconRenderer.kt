package dev.sebesta.dastlauncher.data.icons

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import androidx.core.graphics.createBitmap
import androidx.core.graphics.drawable.toDrawable
import androidx.core.graphics.withClip
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Source alpha at or above which a pixel counts as ink in a silhouette: half coverage. Anti-aliased edge pixels at
 * or over half coverage belong to the glyph, fainter ones are halo and shadow fringe that must not turn into ink.
 */
private const val SILHOUETTE_ALPHA_THRESHOLD = 128

/**
 * Largest share of the icon square a silhouette may ink. A foreground that fills more than this is a plate or a
 * full-bleed picture, and inking it gives a solid blob with no glyph in it, so the app keeps its own icon.
 */
private const val SILHOUETTE_MAX_INK_FRACTION = 0.55f
private const val SILHOUETTE_PROBE_PX = 64

/** Draws a platform drawable into a square bitmap. */
@Suppress("TooManyFunctions")
internal object IconRenderer {
    /** The kind of picture [drawable] gives in [style], or null when [style] is monochrome and it has no glyph. */
    fun kindOf(drawable: Drawable, style: IconStyle): AppIconKind? = when {
        style == IconStyle.Monochrome -> AppIconKind.Monochrome.takeIf { monochromeLayer(drawable) != null }
        drawable is AdaptiveIconDrawable -> AppIconKind.Adaptive
        else -> AppIconKind.Legacy
    }

    fun render(
        drawable: Drawable,
        mask: IconMask,
        style: IconStyle,
        sizePx: Int,
        appIconShape: AppIconShape = AppIconShape.System,
    ): RenderedIcon? {
        val kind = kindOf(drawable, style) ?: return null
        val bitmap = createBitmap(sizePx, sizePx)
        val canvas = Canvas(bitmap)
        when (kind) {
            AppIconKind.Monochrome -> monochromeLayer(drawable)?.let { drawLayers(canvas, sizePx, it) }
            AppIconKind.Legacy -> drawFitted(canvas, drawable, sizePx)
            AppIconKind.Adaptive -> drawAdaptive(canvas, drawable as AdaptiveIconDrawable, mask, sizePx)
            AppIconKind.PackArt -> drawFitted(canvas, drawable, sizePx)
            AppIconKind.Symbol, AppIconKind.Monogram -> error("use BundledGlyphRenderer")
        }
        val output =
            if (kind == AppIconKind.Adaptive && mask == IconMask.None && appIconShape != AppIconShape.System) {
                IconShapeClipPath.clip(bitmap, appIconShape, sizePx)
            } else {
                bitmap
            }
        return RenderedIcon(output, kind)
    }

    /**
     * A pack's own picture, filling the icon box. No plate and no mask: the pack drew its own shape and background.
     * A vector is redrawn at this size and a bitmap is scaled, never cropped, by [drawFitted].
     */
    fun renderPackArt(drawable: Drawable, sizePx: Int): RenderedIcon {
        val bitmap = createBitmap(sizePx, sizePx)
        drawFitted(Canvas(bitmap), drawable, sizePx)
        return RenderedIcon(bitmap, AppIconKind.PackArt)
    }

    /** A themed pack's glyph, fitted into the box; the screen tints it. */
    fun renderPackGlyph(drawable: Drawable, sizePx: Int): RenderedIcon {
        val bitmap = createBitmap(sizePx, sizePx)
        drawFitted(Canvas(bitmap), drawable, sizePx)
        return RenderedIcon(bitmap, AppIconKind.Monochrome)
    }

    /**
     * A silhouette of [drawable] for a themed request with no monochrome glyph to draw, so a themed icon never
     * falls back to the app's colours. The source is the adaptive foreground layer when there is one (the glyph
     * shape, as with a monochrome layer), otherwise the drawable as a whole, fitted as a legacy icon is. Pixels are
     * kept or dropped on source alpha alone: alpha is the coverage that carries the glyph's shape, and gating on
     * luminance as well would erase legitimate white glyphs, whose polarity against an unknown ground is arbitrary.
     * Kept pixels are one opaque ink colour and dropped ones transparent, so the bitmap is an alpha mask the screen
     * tints exactly as it tints a monochrome glyph; the reported kind is [AppIconKind.Monochrome] for that reason.
     * [mask] cuts an adaptive foreground with the device mask, as a colour adaptive icon is cut, and never cuts a
     * single-layer picture, matching [render].
     */
    fun renderSilhouette(drawable: Drawable, mask: IconMask, sizePx: Int): RenderedIcon {
        val source = createBitmap(sizePx, sizePx)
        drawSilhouetteSource(Canvas(source), drawable, mask, sizePx)
        return RenderedIcon(silhouetteOf(source), AppIconKind.Monochrome)
    }

    /**
     * Whether [renderSilhouette] of [drawable] would show a glyph rather than a solid blob. It looks at the
     * unmasked foreground at a small fixed size, so the answer depends on the drawable alone and the kind and the
     * picture of one icon always agree.
     */
    fun hasReadableSilhouette(drawable: Drawable): Boolean {
        val probe = createBitmap(SILHOUETTE_PROBE_PX, SILHOUETTE_PROBE_PX)
        drawSilhouetteSource(Canvas(probe), drawable, IconMask.None, SILHOUETTE_PROBE_PX)
        val pixels = IntArray(SILHOUETTE_PROBE_PX * SILHOUETTE_PROBE_PX)
        probe.getPixels(pixels, 0, SILHOUETTE_PROBE_PX, 0, 0, SILHOUETTE_PROBE_PX, SILHOUETTE_PROBE_PX)
        val inked = pixels.count { Color.alpha(it) >= SILHOUETTE_ALPHA_THRESHOLD }
        return inked in 1..(pixels.size * SILHOUETTE_MAX_INK_FRACTION).toInt()
    }

    private fun drawSilhouetteSource(canvas: Canvas, drawable: Drawable, mask: IconMask, sizePx: Int) {
        val foreground = (drawable as? AdaptiveIconDrawable)?.foreground
        when {
            foreground == null -> drawFitted(canvas, drawable, sizePx)

            mask == IconMask.System -> {
                // A throwaway adaptive icon puts the foreground alone through the drawable's own device mask.
                val masked = AdaptiveIconDrawable(Color.TRANSPARENT.toDrawable(), foreground)
                masked.setBounds(0, 0, sizePx, sizePx)
                masked.draw(canvas)
            }

            else -> drawLayers(canvas, sizePx, foreground)
        }
    }

    private fun silhouetteOf(source: Bitmap): Bitmap {
        val pixels = IntArray(source.width * source.height)
        source.getPixels(pixels, 0, source.width, 0, 0, source.width, source.height)
        for (index in pixels.indices) {
            pixels[index] =
                if (Color.alpha(pixels[index]) >= SILHOUETTE_ALPHA_THRESHOLD) Color.BLACK else Color.TRANSPARENT
        }
        return createBitmap(source.width, source.height).apply {
            setPixels(pixels, 0, source.width, 0, 0, source.width, source.height)
        }
    }

    private fun monochromeLayer(drawable: Drawable): Drawable? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && drawable is AdaptiveIconDrawable) {
            drawable.monochrome
        } else {
            null
        }

    private fun drawAdaptive(canvas: Canvas, icon: AdaptiveIconDrawable, mask: IconMask, sizePx: Int) {
        when (mask) {
            // The drawable clips its own layers with the device mask inside the bounds it is given.
            IconMask.System -> {
                icon.setBounds(0, 0, sizePx, sizePx)
                icon.draw(canvas)
            }

            IconMask.None -> drawLayers(canvas, sizePx, icon.background, icon.foreground)
        }
    }

    // Adaptive layers are 108 dp wide and only the middle 72 dp is the icon, so each layer overhangs the visible
    // square by the platform's extra inset fraction on every side.
    private fun drawLayers(canvas: Canvas, sizePx: Int, vararg layers: Drawable?) {
        val overhang = (sizePx * AdaptiveIconDrawable.getExtraInsetFraction()).roundToInt()
        canvas.withClip(0, 0, sizePx, sizePx) {
            layers.filterNotNull().forEach { layer ->
                layer.setBounds(-overhang, -overhang, sizePx + overhang, sizePx + overhang)
                layer.draw(this)
            }
        }
    }

    // A single-layer picture keeps its whole artwork and its proportions: the design system puts it on a plate.
    private fun drawFitted(canvas: Canvas, drawable: Drawable, sizePx: Int) {
        val width = drawable.intrinsicWidth
        val height = drawable.intrinsicHeight
        if (width > 0 && height > 0) {
            val scale = min(sizePx.toFloat() / width, sizePx.toFloat() / height)
            val fittedWidth = (width * scale).roundToInt()
            val fittedHeight = (height * scale).roundToInt()
            val left = (sizePx - fittedWidth) / 2
            val top = (sizePx - fittedHeight) / 2
            drawable.setBounds(left, top, left + fittedWidth, top + fittedHeight)
        } else {
            drawable.setBounds(0, 0, sizePx, sizePx)
        }
        drawable.draw(canvas)
    }
}
