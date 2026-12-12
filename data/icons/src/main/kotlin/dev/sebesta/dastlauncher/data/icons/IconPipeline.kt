package dev.sebesta.dastlauncher.data.icons

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Rect
import android.util.LruCache
import androidx.core.graphics.createBitmap
import dev.sebesta.dastlauncher.core.model.AppEntryId
import javax.inject.Inject
import javax.inject.Singleton

private const val KIND_CACHE_ENTRIES = 1024

/**
 * Turns an icon request into a bitmap. Everything here blocks, so callers run it off the main thread. This is the one
 * place an icon source is chosen: today the platform's own icon.
 */
@Singleton
internal class IconPipeline @Inject constructor(private val platform: IconPlatform) {
    private val kinds = LruCache<String, AppIconKind>(KIND_CACHE_ENTRIES)
    private val badges = HashMap<Long, Bitmap?>()

    fun render(request: IconRequest): RenderedIcon? {
        val drawable = platform.loadIcon(request.id) ?: return null
        val rendered = IconRenderer.render(drawable, request.mask, request.style, request.sizePx)
        rendered?.let { kinds.put(kindCacheKey(request.id, request.style), it.kind) }
        return rendered
    }

    fun kindOf(id: AppEntryId, style: IconStyle): AppIconKind? {
        val key = kindCacheKey(id, style)
        kinds.get(key)?.let { return it }
        val drawable = platform.loadIcon(id) ?: return null
        return IconRenderer.kindOf(drawable, style)?.also { kinds.put(key, it) }
    }

    /** The badge alone, cropped from where the system drew it on a transparent square. Null when it draws none. */
    @Synchronized
    fun profileBadge(profileSerial: Long): Bitmap? = badges.getOrPut(profileSerial) { drawBadge(profileSerial) }

    fun forgetPackage(packageName: String) {
        kinds.snapshot().keys.filter { it.isKeyOfPackage(packageName) }.forEach(kinds::remove)
    }

    @Synchronized
    fun forgetProfile(profileSerial: Long) {
        kinds.snapshot().keys.filter { it.isKeyOfProfile(profileSerial) }.forEach(kinds::remove)
        badges.remove(profileSerial)
    }

    private fun drawBadge(profileSerial: Long): Bitmap? {
        val size = platform.defaultSizePx
        val bounds = Rect()
        val badged = platform.badgeOnBlank(profileSerial, size, bounds) ?: return null
        val area = Rect(0, 0, size, size).takeIf { it.intersect(bounds) } ?: return null
        val canvasBitmap = createBitmap(size, size)
        badged.setBounds(0, 0, size, size)
        badged.draw(Canvas(canvasBitmap))
        return Bitmap.createBitmap(canvasBitmap, area.left, area.top, area.width(), area.height())
    }
}
