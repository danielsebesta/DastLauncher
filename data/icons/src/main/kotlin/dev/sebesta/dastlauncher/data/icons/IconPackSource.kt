package dev.sebesta.dastlauncher.data.icons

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
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.roundToInt

@Singleton
@Suppress("TooManyFunctions")
internal class IconPackSource @Inject constructor(
    private val platform: IconPackPlatform,
    @IoDispatcher private val dispatcher: CoroutineDispatcher,
    private val filterCache: AppFilterDiskCache? = null,
) : InstalledIconPackCatalog {
    private val scope = CoroutineScope(SupervisorJob() + dispatcher)
    private val lock = Any()
    private val refreshing = Any()
    private var activePacks: List<String> = emptyList()
    private var knownPacks: Set<String> = emptySet()
    private val cache = mutableMapOf<String, CachedPack>()
    private var refreshJob: Job? = null
    private var drawnBefore: List<String>? = null

    private val active = MutableStateFlow<List<IconPackCatalog>>(emptyList())
    private val discovered = MutableStateFlow<List<IconPackCatalog>>(emptyList())
    private val installedOptions = MutableStateFlow<List<InstalledIconPackOption>>(emptyList())
    private val changes = MutableStateFlow(0)

    val activeCatalogs: StateFlow<List<IconPackCatalog>> = active.asStateFlow()

    val discoveredCatalogs: StateFlow<List<IconPackCatalog>> = discovered.asStateFlow()

    override val installedIconPacks: StateFlow<List<InstalledIconPackOption>> = installedOptions.asStateFlow()

    override suspend fun refreshCatalog() = withContext(dispatcher) { doRefresh() }

    override suspend fun previewDrawableName(packageName: String): String? = withContext(dispatcher) {
        representativeDrawable(packageName)
    }

    override suspend fun previewIcon(packageName: String): Drawable? = withContext(dispatcher) {
        val drawableName = representativeDrawable(packageName) ?: return@withContext null
        val metrics = Resources.getSystem().displayMetrics
        val drawable = drawable(packageName, drawableName, metrics.densityDpi) ?: return@withContext null
        drawnPreview(drawable, (PREVIEW_SIZE_DP * metrics.density).roundToInt().coerceAtLeast(1))
    }

    private fun representativeDrawable(packageName: String): String? {
        val pack = discovered.value.firstOrNull { it.packageName == packageName } ?: return null
        return pack.items.firstOrNull { it.drawable in pack.drawableNames }?.drawable
    }

    val revision: StateFlow<Int> = changes.asStateFlow()

    fun setActivePacks(packs: List<String>) {
        val cleaned = packs.filter { it.isNotBlank() }.distinct()
        synchronized(lock) {
            if (cleaned == activePacks) return
            activePacks = cleaned
            knownPacks += cleaned
        }
        scheduleRefresh()
    }

    fun invalidate(packPackage: String) {
        val known = synchronized(lock) { packPackage in knownPacks || packPackage in cache }
        if (!known) return
        platform.forget(packPackage)
        synchronized(lock) { cache.remove(packPackage) }
        scheduleRefresh()
    }

    fun refreshNow() = doRefresh()

    @Suppress("TooGenericExceptionCaught")
    fun drawable(packPackage: String, drawableName: String, densityDpi: Int): Drawable? = try {
        platform.loadDrawable(packPackage, drawableName, densityDpi)
    } catch (_: RuntimeException) {
        null
    } catch (_: OutOfMemoryError) {
        null
    }

    @Suppress("TooGenericExceptionCaught")
    fun hasDrawable(packPackage: String, drawableName: String): Boolean = try {
        platform.hasDrawable(packPackage, drawableName)
    } catch (_: RuntimeException) {
        false
    }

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

    private fun doRefresh() = synchronized(refreshing) { refreshPacks() }

    @Suppress("TooGenericExceptionCaught")
    private fun refreshPacks() {
        val installed = try {
            platform.installedPacks()
        } catch (_: RuntimeException) {
            return
        }
        val entries = installed.map { pack ->
            val cached = synchronized(lock) { cache[pack.packageName] }
            if (cached != null && cached.stamp == pack.stamp()) {
                cached
            } else {
                parsePack(pack)
            }
        }
        filterCache?.keepOnly(installed.map { it.packageName }.toSet())
        val activeSnapshot = synchronized(lock) { activePacks }
        synchronized(lock) {
            cache.clear()
            entries.forEach { entry -> cache[entry.catalog.packageName] = entry }
            knownPacks = entries.map { entry -> entry.catalog.packageName }.toSet() + activeSnapshot
        }
        discovered.value = entries.map { entry -> entry.catalog }
        installedOptions.value = installed.map { pack ->
            InstalledIconPackOption(pack.packageName, pack.label, pack.themed)
        }.sortedBy { it.label.lowercase() }
        val shown = activeSnapshot.map { packPackage ->
            entries.firstOrNull { entry -> entry.catalog.packageName == packPackage }?.catalog
                ?: IconPackCatalog(packageName = packPackage, installed = false, readable = false)
        }
        active.value = shown
        val drawn = (shown + entries.map { it.catalog }).map { it.drawnAs() }
        if (drawn != drawnBefore) changes.update { it + 1 }
        drawnBefore = drawn
    }

    private fun parsePack(pack: InstalledIconPack): CachedPack {
        filterCache?.read(pack.packageName, pack.stamp())?.let { stored -> return CachedPack(stored.stamp, stored) }
        val parsed = readingPack { platform.appFilter(pack.packageName)?.use { AppFilterParser.parse(it.parser) } }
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
        filterCache?.write(catalog)
        return CachedPack(stamp, catalog)
    }

    private fun drawableListOf(packPackage: String): List<String>? =
        readingPack { platform.drawableList(packPackage)?.use { DrawableListParser.parse(it.parser) } }

    @Suppress("TooGenericExceptionCaught")
    private fun <T> readingPack(read: () -> T?): T? = try {
        read()
    } catch (_: Exception) {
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

    private fun IconPackCatalog.drawnAs() = "$packageName@$stamp:$installed:$readable:$themed"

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
