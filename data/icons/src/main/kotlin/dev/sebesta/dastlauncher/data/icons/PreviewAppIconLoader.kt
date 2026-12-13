package dev.sebesta.dastlauncher.data.icons

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.os.Build
import androidx.core.graphics.createBitmap
import androidx.core.graphics.drawable.toDrawable
import coil3.ImageLoader
import dev.sebesta.dastlauncher.core.model.AppEntryId
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext

private const val PREVIEW_SIZE_PX = 144
private const val PREVIEW_MEMORY_CLASS_MB = 256
private const val HUE_DEGREES = 360
private const val SAFE_ZONE_FRACTION = 0.61f

/**
 * An [AppIconLoader] for `@Preview`s and screenshot tests. It draws a coloured icon from the package name, so the same
 * app always looks the same: adaptive when the activity name is even in length, a round legacy icon when odd.
 * Adaptive icons carry a monochrome layer too, so a preview can show the themed glyph.
 * It reads nothing from the device and shows no profile badge.
 *
 * @param themedOn whether [themedIcons] starts on, for previews of the themed look.
 */
class PreviewAppIconLoader(context: Context, themedOn: Boolean = false) : AppIconLoader {
    private val platform = PreviewIconPlatform()
    private val pipeline = IconPipeline(platform)

    override val imageLoader: ImageLoader =
        createIconImageLoader(context, pipeline, platform, Dispatchers.Default)

    override val revision: StateFlow<Int> = MutableStateFlow(0)

    override val privateProfileSerial: StateFlow<Long?> = MutableStateFlow(null)

    override val themedIcons: StateFlow<Boolean> = MutableStateFlow(themedOn)

    override fun setPrivateProfileSerial(serial: Long?) = Unit

    override suspend fun kindOf(id: AppEntryId, style: IconStyle): AppIconKind? =
        withContext(Dispatchers.Default) { pipeline.kindOf(id, style) }

    override suspend fun profileBadge(profileSerial: Long): Bitmap? = null

    override fun invalidatePackage(packageName: String) = Unit

    override fun invalidateProfile(profileSerial: Long) = Unit
}

private class PreviewIconPlatform : IconPlatform {
    override val defaultSizePx: Int = PREVIEW_SIZE_PX
    override val densityDpi: Int = 0
    override val memoryClassMb: Int = PREVIEW_MEMORY_CLASS_MB

    override fun loadIcon(id: AppEntryId): Drawable {
        val hue = Math.floorMod(id.packageName.hashCode(), HUE_DEGREES).toFloat()
        val colour = Color.HSVToColor(floatArrayOf(hue, 0.55f, 0.85f))
        return if (id.activityName.length % 2 == 0) {
            adaptive(colour)
        } else {
            GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(colour)
                setSize(PREVIEW_SIZE_PX, PREVIEW_SIZE_PX)
            }
        }
    }

    override fun badgeOnBlank(profileSerial: Long, sizePx: Int, badgeBounds: Rect): Drawable? = null

    /** An adaptive icon whose monochrome layer is a white disc: a glyph shape the themed tint can show. */
    private fun adaptive(colour: Int): AdaptiveIconDrawable {
        val background = colour.toDrawable()
        val foreground = Color.WHITE.toDrawable()
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return AdaptiveIconDrawable(background, foreground)
        }
        return AdaptiveIconDrawable(background, foreground, discGlyph())
    }

    private fun discGlyph(): Drawable {
        val bitmap = createBitmap(PREVIEW_SIZE_PX, PREVIEW_SIZE_PX)
        val centre = PREVIEW_SIZE_PX / 2f
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        // Inside the 66 dp safe zone of the 108 dp layer, as a real glyph is: filling the layer would be
        // clipped to a near-square by the layer overhang when it is drawn.
        Canvas(bitmap).drawCircle(centre, centre, centre * SAFE_ZONE_FRACTION, paint)
        return BitmapDrawable(null, bitmap)
    }
}
