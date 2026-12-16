package dev.sebesta.dastlauncher.data.icons

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Rect
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.graphics.drawable.LayerDrawable
import dev.sebesta.dastlauncher.core.model.AppEntryId

class FakeIconPlatform(
    override val defaultSizePx: Int = 48,
    override val memoryClassMb: Int = 256,
) : IconPlatform {
    override val densityDpi: Int = 320
    val icons = mutableMapOf<AppEntryId, () -> Drawable>()
    val loads = mutableListOf<AppEntryId>()
    val badgedProfiles = mutableSetOf<Long>()
    val lastUpdateTimes = mutableMapOf<AppEntryId, Long>()
    var packRev: String = IconPlatform.PLATFORM_PACK_REVISION
    val privateProfiles = mutableSetOf<Long>()

    override fun loadIcon(id: AppEntryId): Drawable? {
        loads += id
        return icons[id]?.invoke()
    }

    override fun packageLastUpdateTime(id: AppEntryId): Long = lastUpdateTimes[id] ?: 0L

    override fun packRevision(): String = packRev

    override fun isPrivateProfile(profileSerial: Long): Boolean = profileSerial in privateProfiles

    override fun badgeOnBlank(profileSerial: Long, sizePx: Int, badgeBounds: Rect): Drawable? {
        if (profileSerial !in badgedProfiles) return null
        val blank = BitmapDrawable(null, Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888))
        val badge =
            BitmapDrawable(
                null,
                Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888).apply {
                    eraseColor(Color.RED)
                },
            )
        val half = sizePx / 2
        badgeBounds.set(half, half, sizePx, sizePx)
        return LayerDrawable(arrayOf(blank, badge)).apply { setLayerInset(1, half, half, 0, 0) }
    }
}
