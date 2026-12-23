package dev.sebesta.dastlauncher.data.icons

import android.graphics.Bitmap
import coil3.ImageLoader
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.icons.symbols.IconGlyphTintPalette
import kotlinx.coroutines.flow.StateFlow

interface AppIconLoader {
    val imageLoader: ImageLoader

    val revision: StateFlow<Int>

    val shownStyle: StateFlow<IconStyle>

    fun revisionOf(packageName: String): Int = revision.value

    val privateProfileSerial: StateFlow<Long?>

    fun setPrivateProfileSerial(serial: Long?)

    suspend fun kindOf(id: AppEntryId, style: IconStyle = IconStyle.Colour): AppIconKind?

    fun cachedKindOf(id: AppEntryId, style: IconStyle = IconStyle.Colour): AppIconKind? = null

    fun cachedBitmap(
        id: AppEntryId,
        sizePx: Int,
        shape: AppIconShape,
        style: IconStyle,
        palette: IconGlyphTintPalette,
    ): Bitmap? = null

    val preloader: AppIconPreloader
        get() = AppIconPreloader.NoOp

    suspend fun profileBadge(profileSerial: Long): Bitmap?

    fun invalidatePackage(packageName: String)

    fun invalidateProfile(profileSerial: Long)

    fun trimMemory(level: Int) = Unit
}
