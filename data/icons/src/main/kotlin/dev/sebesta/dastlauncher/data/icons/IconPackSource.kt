package dev.sebesta.dastlauncher.data.icons

import android.content.pm.PackageManager
import android.content.res.Resources
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import androidx.core.graphics.createBitmap
import androidx.core.graphics.drawable.toDrawable
import dev.sebesta.dastlauncher.core.common.IoDispatcher
import dev.sebesta.dastlauncher.data.icons.resolve.IconPackCatalog
import dev.sebesta.dastlauncher.data.icons.resolve.IconResolver
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.xmlpull.v1.XmlPullParserException
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.roundToInt

/**
 * The installed icon packs, their parsed mappings and their drawables, kept in memory only.
 *
 * Discovery and parsing run off the main thread, never while a row is drawn: [setActivePacks] and [invalidate]
 * schedule a refresh and the pipeline reads the last finished snapshot meanwhile. A pack is re-read only when its
 * version stamp changed, and dropped when it is uninstalled, so an install, update or removal is picked up by the
 * next refresh. [revision] counts finished refreshes, so the icon loader can forget finished icons then.
 */
@Singleton
@Suppress("TooManyFunctions")
internal class IconPackSource @Inject constructor(
    private val platform: IconPackPlatform,
    @IoDispatcher private val dispatcher: CoroutineDispatcher,
) : InstalledIconPackCatalog {
    private val scope = CoroutineScope(SupervisorJob() + dispatcher)
    private val lock = Any()
    private var activePacks: List<String> = emptyList()
    private var knownPacks: Set<String> = emptySet()
    private val cache = mutableMapOf<String, CachedPack>()
    private var refreshJob: Job? = null

    private val active = MutableStateFlow<List<IconPackCatalog>>(emptyList())
    private val discovered = MutableStateFlow<List<IconPackCatalog>>(emptyList())
    private val installedOptions = MutableStateFlow<List<InstalledIconPackOption>>(emptyList())
    private val changes = MutableStateFlow(0)

    /** The catalogs in use, in the order the settings store chose; a pack that is gone reads as not installed. */
    val activeCatalogs: StateFlow<List<IconPackCatalog>> = active.asStateFlow()

    /** Every installed pack the last refresh found, parsed, for a settings surface to list. */
    val discoveredCatalogs: StateFlow<List<IconPackCatalog>> = discovered.asStateFlow()

    override val installedIconPacks: StateFlow<List<InstalledIconPackOption>> = installedOptions.asStateFlow()

    override suspend fun refreshCatalog() = withContext(dispatcher) { doRefresh() }

    override suspend fun previewDrawableName(packageName: String): String? = withContext(dispatcher) {
        representativeDrawable(packageName)
    }

    /**
     * The pack's representative icon, already drawn into a small bitmap here, off the main thread. Handing the pack's
     * own drawable to a view would let a huge or broken pack bitmap fail while the screen draws, where nothing can
     * catch it; a preview that cannot be drawn is simply missing.
     */
    override suspend fun previewIcon(packageName: String): Drawable? = withContext(dispatcher) {
        val drawableName = representativeDrawable(packageName) ?: return@withContext null
        val metrics = Resources.getSystem().displayMetrics
        val drawable = drawable(packageName, drawableName, metrics.densityDpi) ?: return@withContext null
        drawnPreview(drawable, (PREVIEW_SIZE_DP * metrics.density).roundToInt().coerceAtLeast(1))
    }

    /** The first mapped drawable that actually exists in the pack, which is what the preview draws. */
    private fun representativeDrawable(packageName: String): String? {
        val pack = discovered.value.firstOrNull { it.packageName == packageName } ?: return null
        return pack.items.firstOrNull { it.drawable in pack.drawableNames }?.drawable
    }

    /** Counts every finished refresh; the first value is the state before any refresh ran. */
    val revision: StateFlow<Int> = changes.asStateFlow()

    /** Sets the packs in use and their order, and schedules a refresh when either changed. */
    fun setActivePacks(packs: List<String>) {
        val cleaned = packs.filter { it.isNotBlank() }.distinct()
        synchronized(lock) {
            if (cleaned == activePacks) return
            activePacks = cleaned
            knownPacks += cleaned
        }
        scheduleRefresh()
    }

    /**
     * Forgets one pack after it was installed, updated or removed, and schedules a refresh. A package that is not a
     * known pack is ignored, so an ordinary app change never triggers a scan.
     */
    fun invalidate(packPackage: String) {
        val known = synchronized(lock) { packPackage in knownPacks || packPackage in cache }
        if (!known) return
        platform.forget(packPackage)
        synchronized(lock) { cache.remove(packPackage) }
        scheduleRefresh()
    }

    /** Reads the packs now, on the caller's thread. Callers run this off the main thread; tests call it directly. */
    fun refreshNow() = doRefresh()

    /**
     * The pack's named drawable at the launcher density, or null when the pack cannot give it. A pack is another
     * app's resources: it can be removed mid-read, name a resource that is broken, or hold a bitmap too large to
     * decode, and none of that may take the launcher down, so every failure reads as a missing drawable and the
     * pipeline falls through to the next source. Missing drawables do not compose legacy iconback layers.
     */
    @Suppress("TooGenericExceptionCaught")
    fun drawable(packPackage: String, drawableName: String, densityDpi: Int): Drawable? = try {
        platform.loadDrawable(packPackage, drawableName, densityDpi)
    } catch (_: RuntimeException) {
        null
    } catch (_: OutOfMemoryError) {
        null
    }

    /**
     * Revision stamp of the active installed and readable packs in priority order, or
     * [IconPlatform.PLATFORM_PACK_REVISION] when no pack is active.
     */
    fun activePackRevision(): String {
        val catalogs = active.value.filter { it.installed && it.readable }
        if (catalogs.isEmpty()) return IconPlatform.PLATFORM_PACK_REVISION
        return catalogs.joinToString("|") { "${it.packageName}@${it.stamp}" }
    }

    private fun scheduleRefresh() {
        synchronized(lock) {
            refreshJob?.cancel()
            refreshJob = scope.launch { doRefresh() }
        }
    }

    @Suppress("TooGenericExceptionCaught")
    private fun doRefresh() {
        // The package manager can refuse or fail mid-scan, for example while a pack is being installed; the last
        // finished snapshot stays in use and the next install, update or settings visit scans again.
        val installed = try {
            platform.installedPacks()
        } catch (_: RuntimeException) {
            return
        }
        val activeSnapshot = synchronized(lock) { activePacks }
        val entries = installed.map { pack ->
            val cached = synchronized(lock) { cache[pack.packageName] }
            if (cached != null && cached.stamp == pack.stamp()) {
                cached
            } else {
                parsePack(pack)
            }
        }
        synchronized(lock) {
            cache.clear()
            entries.forEach { entry -> cache[entry.catalog.packageName] = entry }
            knownPacks = entries.map { entry -> entry.catalog.packageName }.toSet() + activeSnapshot
        }
        discovered.value = entries.map { entry -> entry.catalog }
        installedOptions.value = installed.map { pack ->
            InstalledIconPackOption(pack.packageName, pack.label, pack.themed)
        }.sortedBy { it.label.lowercase() }
        active.value = activeSnapshot.map { packPackage ->
            entries.firstOrNull { entry -> entry.catalog.packageName == packPackage }?.catalog
                ?: IconPackCatalog(packageName = packPackage, installed = false, readable = false)
        }
        changes.update { it + 1 }
    }

    private fun parsePack(pack: InstalledIconPack): CachedPack {
        var parsed: ParsedAppFilter? = null
        try {
            platform.appFilter(pack.packageName)?.use { opened -> parsed = AppFilterParser.parse(opened.parser) }
        } catch (_: XmlPullParserException) {
            parsed = null
        } catch (_: IOException) {
            parsed = null
        } catch (_: PackageManager.NameNotFoundException) {
            // The pack was uninstalled between the scan and the read.
            parsed = null
        } catch (_: RuntimeException) {
            // A pack whose resources cannot be read at all counts as unreadable, like a broken mapping file.
            parsed = null
        } catch (_: OutOfMemoryError) {
            // A mapping file too large to hold is as unusable as a broken one.
            parsed = null
        } catch (_: StackOverflowError) {
            parsed = null
        }
        val drawableNames = drawableListOf(pack.packageName)
        val items = parsed?.items.orEmpty()
        val calendars = parsed?.calendars.orEmpty()
        val stamp = pack.stamp()
        val catalog = IconPackCatalog(
            packageName = pack.packageName,
            items = items,
            calendars = calendars,
            drawableNames = drawableNames?.toSet() ?: knownDrawableNames(items, calendars),
            installed = true,
            readable = parsed != null,
            themed = pack.themed,
            stamp = stamp,
        )
        return CachedPack(stamp, catalog)
    }

    private fun drawableListOf(packPackage: String): List<String>? = try {
        platform.drawableList(packPackage)?.use { opened -> DrawableListParser.parse(opened.parser) }
    } catch (_: XmlPullParserException) {
        null
    } catch (_: IOException) {
        null
    } catch (_: PackageManager.NameNotFoundException) {
        null
    } catch (_: RuntimeException) {
        null
    } catch (_: OutOfMemoryError) {
        null
    } catch (_: StackOverflowError) {
        null
    }

    private data class CachedPack(
        val stamp: String,
        val catalog: IconPackCatalog,
    )

    private fun InstalledIconPack.stamp(): String = "$versionCode:$lastUpdateTime"
}

private const val PREVIEW_SIZE_DP = 48

@Suppress("TooGenericExceptionCaught")
private fun drawnPreview(drawable: Drawable, sizePx: Int): Drawable? = try {
    val bitmap = createBitmap(sizePx, sizePx)
    val copy = drawable.constantState?.newDrawable()?.mutate() ?: drawable
    copy.setBounds(0, 0, sizePx, sizePx)
    copy.draw(Canvas(bitmap))
    bitmap.toDrawable(Resources.getSystem())
} catch (_: RuntimeException) {
    null
} catch (_: OutOfMemoryError) {
    null
}

private fun knownDrawableNames(
    items: List<IconPackCatalog.Item>,
    calendars: List<IconPackCatalog.Calendar>,
): Set<String> {
    val names = items.map { item -> item.drawable }.toMutableSet()
    val calendarNames = calendars.flatMap { calendar ->
        (1..IconResolver.CALENDAR_DAY_COUNT).map { day -> calendar.prefix + day }
    }
    return names + calendarNames
}
