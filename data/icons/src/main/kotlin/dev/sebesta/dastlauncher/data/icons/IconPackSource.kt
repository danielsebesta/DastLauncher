package dev.sebesta.dastlauncher.data.icons

import android.content.res.Resources
import android.graphics.drawable.Drawable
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

    override suspend fun previewIcon(packageName: String): Drawable? = withContext(dispatcher) {
        val drawableName = representativeDrawable(packageName) ?: return@withContext null
        drawable(packageName, drawableName, Resources.getSystem().displayMetrics.densityDpi)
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

    /** The pack's named drawable at the launcher density. Missing drawables do not compose legacy iconback layers. */
    fun drawable(packPackage: String, drawableName: String, densityDpi: Int): Drawable? =
        platform.loadDrawable(packPackage, drawableName, densityDpi)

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

    private fun doRefresh() {
        val installed = platform.installedPacks()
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
        } catch (_: RuntimeException) {
            // A pack whose resources cannot be read at all counts as unreadable, like a broken mapping file.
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
    } catch (_: RuntimeException) {
        null
    }

    private data class CachedPack(
        val stamp: String,
        val catalog: IconPackCatalog,
    )

    private fun InstalledIconPack.stamp(): String = "$versionCode:$lastUpdateTime"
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
