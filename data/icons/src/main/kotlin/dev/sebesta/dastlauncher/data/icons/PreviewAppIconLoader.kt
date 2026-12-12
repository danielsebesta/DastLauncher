package dev.sebesta.dastlauncher.data.icons

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Rect
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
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

/**
 * An [AppIconLoader] for `@Preview`s and screenshot tests. It draws a coloured icon from the package name, so the same
 * app always looks the same: adaptive when the activity name is even in length, a round legacy icon when odd.
 * It reads nothing from the device and shows no profile badge.
 */
class PreviewAppIconLoader(context: Context) : AppIconLoader {
    private val platform = PreviewIconPlatform()
    private val pipeline = IconPipeline(platform)

    override val imageLoader: ImageLoader =
        createIconImageLoader(context, pipeline, platform, Dispatchers.Default)

    override val revision: StateFlow<Int> = MutableStateFlow(0)

    override val privateProfileSerial: StateFlow<Long?> = MutableStateFlow(null)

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
            AdaptiveIconDrawable(colour.toDrawable(), Color.WHITE.toDrawable())
        } else {
            GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(colour)
                setSize(PREVIEW_SIZE_PX, PREVIEW_SIZE_PX)
            }
        }
    }

    override fun badgeOnBlank(profileSerial: Long, sizePx: Int, badgeBounds: Rect): Drawable? = null
}
