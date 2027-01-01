package dev.sebesta.dastlauncher.data.icons

import android.content.Context
import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.os.Build
import androidx.core.graphics.createBitmap
import androidx.core.graphics.drawable.toDrawable
import coil3.ImageLoader
import dev.sebesta.dastlauncher.core.model.AppEntryId
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext

private const val PREVIEW_SIZE_PX = 144
private const val PREVIEW_MEMORY_CLASS_MB = 256
private const val HUE_DEGREES = 360
private const val SAFE_ZONE_FRACTION = 0.61f

class PreviewAppIconLoader(
    context: Context,
    style: IconStyle = IconStyle.Monochrome,
    private val dispatcher: CoroutineDispatcher = Dispatchers.Default,
) : AppIconLoader {
    private val platform = PreviewIconPlatform()
    private val pipeline = IconPipeline(platform)

    override val imageLoader: ImageLoader =
        createIconImageLoader(context, pipeline, platform, dispatcher)

    override val revision: StateFlow<Int> = MutableStateFlow(0)

    override val shownStyle: StateFlow<IconStyle> = MutableStateFlow(style)

    override val privateProfileSerial: StateFlow<Long?> = MutableStateFlow(null)

    override fun setPrivateProfileSerial(serial: Long?) = Unit

    override suspend fun kindOf(id: AppEntryId, style: IconStyle): AppIconKind? =
        withContext(dispatcher) { pipeline.kindOf(id, style) }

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
            LayerDrawable(arrayOf(disc(colour), disc(Color.WHITE))).apply {
                val inset = PREVIEW_SIZE_PX / 3
                setLayerInset(1, inset, inset, inset, inset)
            }
        }
    }

    private fun disc(colour: Int) = GradientDrawable().apply {
        shape = GradientDrawable.OVAL
        setColor(colour)
        setSize(PREVIEW_SIZE_PX, PREVIEW_SIZE_PX)
    }

    override fun badgeOnBlank(profileSerial: Long, sizePx: Int, badgeBounds: Rect): Drawable? = null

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
        Canvas(bitmap).drawCircle(centre, centre, centre * SAFE_ZONE_FRACTION, paint)
        return bitmap.toDrawable(Resources.getSystem())
    }
}
