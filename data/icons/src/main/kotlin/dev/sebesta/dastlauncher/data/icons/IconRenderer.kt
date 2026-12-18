package dev.sebesta.dastlauncher.data.icons

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import androidx.core.graphics.createBitmap
import androidx.core.graphics.withClip
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import kotlin.math.min
import kotlin.math.roundToInt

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

    /** An adaptive icon's foreground alone on transparency, for derived-glyph extraction. */
    fun renderForeground(drawable: Drawable, sizePx: Int): Bitmap? {
        val adaptive = drawable as? AdaptiveIconDrawable ?: return null
        val bitmap = createBitmap(sizePx, sizePx)
        drawLayers(Canvas(bitmap), sizePx, adaptive.foreground)
        return bitmap
    }

    /** A themed pack's glyph, fitted into the box; the screen tints it. */
    fun renderPackGlyph(drawable: Drawable, sizePx: Int): RenderedIcon {
        val bitmap = createBitmap(sizePx, sizePx)
        drawFitted(Canvas(bitmap), drawable, sizePx)
        return RenderedIcon(bitmap, AppIconKind.Monochrome)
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
