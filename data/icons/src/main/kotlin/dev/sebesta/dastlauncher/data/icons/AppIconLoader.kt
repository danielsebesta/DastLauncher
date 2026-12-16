package dev.sebesta.dastlauncher.data.icons

import android.graphics.Bitmap
import coil3.ImageLoader
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.icons.symbols.IconGlyphTintPalette
import kotlinx.coroutines.flow.StateFlow

/**
 * App icons for the launcher's rows, favourites and sheets.
 *
 * Icons are drawn by Coil: give [imageLoader] to `AsyncImage` and pass an [AppEntryId] as the model. The system loads
 * the icon for the profile the id names, off the main thread, and the result stays in a size-bounded memory cache.
 * Choose the picture with [iconMask] and [iconStyle] on the request. Nothing is written to disk, so nothing about a
 * private-profile app outlives the process.
 */
interface AppIconLoader {
    /** The loader to pass to Coil. It resolves only [AppEntryId] models. */
    val imageLoader: ImageLoader

    /**
     * Counts every time icons were forgotten with [invalidatePackage] or [invalidateProfile]. A screen that shows an
     * icon puts it on its request (`memoryCacheKeyExtra`), so an icon that is already on screen is asked for again
     * and not left as it was.
     */
    val revision: StateFlow<Int>

    /**
     * The Private Space's profile serial once the app index knows one, or null. Icons of that profile are asked for
     * with the memory cache off, so a private app's picture does not stay behind once its row is gone (app index spec
     * rule 63).
     */
    val privateProfileSerial: StateFlow<Long?>

    /**
     * Whether icons are asked for as themed monochrome glyphs (customisation spec rule 20). A screen showing an icon
     * follows it, so turning the switch re-asks every shown icon in the other style at once.
     */
    val themedIcons: StateFlow<Boolean>

    /**
     * Tells the loader which profile is the Private Space. The app index calls it as it sees the space appear, lock and
     * go away, and nothing else does, so no other surface can decide to keep a private icon.
     */
    fun setPrivateProfileSerial(serial: Long?)

    /**
     * What the icon of [id] is, or null when it cannot be loaded (the app is gone, the profile is locked, or [style] is
     * [IconStyle.Monochrome] and the app has no such layer). Decides whether the icon needs a plate.
     */
    suspend fun kindOf(id: AppEntryId, style: IconStyle = IconStyle.Colour): AppIconKind?

    /**
     * Synchronous in-memory lookup of an already-resolved kind for [id] and [style], or null when not yet cached.
     * Safe to call on the main thread during composition so warm icons avoid a frame of loading state.
     */
    fun cachedKindOf(id: AppEntryId, style: IconStyle = IconStyle.Colour): AppIconKind? = null

    /** Returns the exact rendered bitmap already in RAM, without starting a fetch. */
    fun cachedBitmap(
        id: AppEntryId,
        sizePx: Int,
        shape: AppIconShape,
        style: IconStyle,
        palette: IconGlyphTintPalette,
    ): Bitmap? = null

    /** Preloads app icons into the memory and disk caches ahead of scroll and rail jumps. */
    val preloader: AppIconPreloader
        get() = AppIconPreloader.NoOp

    /**
     * The system's badge for a work, clone or private profile, ready for the design system's profile badge. Null for
     * the personal profile and wherever the system gives no badge, in which case the design system's own work glyph
     * stands in.
     */
    suspend fun profileBadge(profileSerial: Long): Bitmap?

    /**
     * Forgets every loaded icon of [packageName] in all profiles, after the app is updated or changed, and raises
     * [revision].
     */
    fun invalidatePackage(packageName: String)

    /**
     * Forgets every loaded icon and the badge of one profile, after it is removed, locked or turned off, and raises
     * [revision].
     */
    fun invalidateProfile(profileSerial: Long)
}
