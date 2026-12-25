package dev.sebesta.dastlauncher.data.icons

import android.content.Context
import android.graphics.Bitmap
import coil3.BitmapImage
import coil3.ImageLoader
import coil3.memory.MemoryCache
import coil3.request.SuccessResult
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.sebesta.dastlauncher.core.common.DefaultDispatcher
import dev.sebesta.dastlauncher.core.common.IoDispatcher
import dev.sebesta.dastlauncher.core.datastore.LauncherSettingsStore
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.icons.choice.PerAppIconChoiceRepository
import dev.sebesta.dastlauncher.data.icons.symbols.IconGlyphTintPalette
import dev.sebesta.dastlauncher.data.settings.SettingsRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
@Suppress("TooManyFunctions", "LongParameterList")
internal class PlatformAppIconLoader @Inject constructor(
    @ApplicationContext private val context: Context,
    private val pipeline: IconPipeline,
    @AppIconImages override val imageLoader: ImageLoader,
    @IoDispatcher private val dispatcher: CoroutineDispatcher,
    private val packSource: IconPackSource,
    private val packPlatform: IconPackPlatform,
    private val hostConfiguration: IconHostConfiguration,
    private val wallpaperAccentStamp: WallpaperAccentStamp,
    private val settingsStore: LauncherSettingsStore,
    private val iconChoices: PerAppIconChoiceRepository,
    settingsRepository: SettingsRepository,
    @IconsScope scope: CoroutineScope,
    @DefaultDispatcher private val prefetchDispatcher: CoroutineDispatcher = Dispatchers.Default,
) : AppIconLoader,
    AppIconPreloader,
    IconAdjuster {
    private val forgotten = MutableStateFlow(0)
    private val revisionCounter = AtomicInteger(0)
    private val everyIconRevision = MutableStateFlow(0)
    private val packageRevisions = ConcurrentHashMap<String, Int>()
    private val privateProfile = MutableStateFlow<Long?>(null)
    private val currentShape = AtomicReference(AppIconShape.System)
    private val currentPalette = AtomicReference(IconGlyphTintPalette.Untinted)
    private val prefetchScope = CoroutineScope(SupervisorJob() + prefetchDispatcher)
    private val prefetchQueue = IconPrefetchQueue(prefetchScope, ::prefetch)
    private val firstScreenIcons = FirstScreenIcons()
    private val shapeKnown = AtomicBoolean(false)
    private val paletteKnown = AtomicBoolean(false)
    private val styleKnown = AtomicBoolean(false)

    private val iconStyle = MutableStateFlow(IconStyle.Monochrome)

    override val shownStyle: StateFlow<IconStyle> = iconStyle.asStateFlow()

    override val revision: StateFlow<Int> = forgotten.asStateFlow()

    override val privateProfileSerial: StateFlow<Long?> = privateProfile.asStateFlow()

    override val preloader: AppIconPreloader = this

    init {
        scope.launch { settingsStore.iconPacks.collect { packs -> packSource.setActivePacks(packs) } }
        scope.launch {
            settingsStore.iconShape.collect { key ->
                currentShape.set(AppIconShape.fromKey(key))
                shapeKnown.set(true)
                releaseWarmupWhenShownStyleIsKnown()
            }
        }
        scope.launch {
            settingsRepository.appearance.collect { appearance ->
                iconStyle.value = if (appearance.originalIcons) IconStyle.Colour else IconStyle.Monochrome
                pipeline.setTweaks(appearance.iconTweaks)
                styleKnown.set(true)
                releaseWarmupWhenShownStyleIsKnown()
            }
        }
        scope.launch {
            var previous: Map<AppEntryId, dev.sebesta.dastlauncher.data.icons.resolve.PerAppIconChoice>? = null
            iconChoices.choices.collect { choices ->
                val before = previous
                previous = choices
                if (before == null) return@collect
                val changed = (before.keys + choices.keys).filter { before[it] != choices[it] }
                if (changed.isEmpty()) return@collect
                for (id in changed) {
                    pipeline.forgetEntry(id)
                    imageLoader.removeFromMemoryCache { it.isKeyOfEntry(id) }
                }
                forgetPackages(changed.map { it.packageName })
            }
        }
        scope.launch {
            packSource.revision.collect { finished ->
                if (finished == 0) return@collect
                forgetFinishedIcons()
            }
        }
        scope.launch {
            combine(
                settingsStore.themeMode,
                settingsRepository.appearance,
                wallpaperAccentStamp.changes(),
            ) { mode, appearance, accentStamp ->
                val host = context.resources.configuration
                val effective = IconThemeConfiguration.effective(host, mode)
                hostConfiguration.update(effective)
                effective.uiMode to IconThemeConfiguration.appearanceKey(appearance, accentStamp)
            }.distinctUntilChanged().drop(1).collect { _ ->
                packPlatform.forgetAll()
                forgetFinishedIcons()
            }
        }
    }

    internal fun updateGlyphTintPalette(palette: IconGlyphTintPalette) {
        currentPalette.set(palette)
        paletteKnown.set(true)
        releaseWarmupWhenShownStyleIsKnown()
    }

    private fun releaseWarmupWhenShownStyleIsKnown() {
        if (shapeKnown.get() && paletteKnown.get() && styleKnown.get()) prefetchQueue.releaseWarmup()
    }

    private fun forgetFinishedIcons() {
        pipeline.forgetAllKinds()
        imageLoader.memoryCache?.clear()
        forgetEveryIcon()
    }

    private fun forgetEveryIcon() {
        firstScreenIcons.clear()
        val next = revisionCounter.incrementAndGet()
        everyIconRevision.update { maxOf(it, next) }
        forgotten.update { maxOf(it, next) }
    }

    private fun forgetPackages(packageNames: Collection<String>) {
        firstScreenIcons.forget { key -> packageNames.any { key.isKeyOfPackage(it) } }
        val next = revisionCounter.incrementAndGet()
        packageNames.forEach { packageRevisions.merge(it, next, ::maxOf) }
        forgotten.update { maxOf(it, next) }
    }

    override fun revisionOf(packageName: String): Int =
        maxOf(everyIconRevision.value, packageRevisions[packageName] ?: 0)

    override fun setPrivateProfileSerial(serial: Long?) {
        privateProfile.value = serial
        pipeline.setPrivateProfileSerial(serial)
    }

    override suspend fun kindOf(id: AppEntryId, style: IconStyle): AppIconKind? {
        pipeline.cachedKindOf(id, style)?.let { return it }
        return withContext(dispatcher) {
            attemptIconLoad { pipeline.kindOf(id, style, shape = currentShape.get()) }
        }
    }

    override fun cachedKindOf(id: AppEntryId, style: IconStyle): AppIconKind? =
        pipeline.cachedKindOf(id, style)

    override fun cachedBitmap(
        id: AppEntryId,
        sizePx: Int,
        shape: AppIconShape,
        style: IconStyle,
        palette: IconGlyphTintPalette,
    ): Bitmap? {
        if (id.profileSerial == privateProfile.value || pipeline.isPrivateProfile(id.profileSerial)) return null
        val mask = if (shape == AppIconShape.System) IconMask.System else IconMask.None
        val request = IconRequest(id, mask, style, sizePx, palette, shape)
        val cache = imageLoader.memoryCache ?: return null
        val key = MemoryCache.Key(request.cacheKey(), mapOf(REVISION_KEY to revisionOf(id.packageName).toString()))
        return (cache[key]?.image as? BitmapImage)?.bitmap ?: firstScreenIcons[key]
    }

    override fun adjust(id: AppEntryId): IconAdjustment {
        val adjustment = pipeline.adjust(id)
        return IconAdjustment { request, conversion ->
            withContext(dispatcher) { attemptIconLoad { adjustment.render(request, conversion) } }
        }
    }

    override suspend fun profileBadge(profileSerial: Long): Bitmap? =
        withContext(dispatcher) { attemptIconLoad { pipeline.profileBadge(profileSerial) } }

    override fun invalidatePackage(packageName: String) {
        pipeline.forgetPackage(packageName)
        imageLoader.removeFromMemoryCache { it.isKeyOfPackage(packageName) }
        packSource.invalidate(packageName)
        forgetPackages(listOf(packageName))
    }

    override fun invalidateProfile(profileSerial: Long) {
        pipeline.forgetProfile(profileSerial)
        imageLoader.removeFromMemoryCache { it.isKeyOfProfile(profileSerial) }
        forgetEveryIcon()
    }

    override fun trimMemory(level: Int) {
        if (IconTrimPolicy.dropsFirstScreenIcons(level)) firstScreenIcons.clear()
    }

    override suspend fun prefetch(ids: List<AppEntryId>, sizePx: Int) {
        prefetchAsShown(ids, sizePx, currentShape.get(), currentPalette.get())
    }

    internal suspend fun prefetchAsShown(
        ids: List<AppEntryId>,
        sizePx: Int,
        shape: AppIconShape,
        palette: IconGlyphTintPalette,
        keepForFirstScreen: Boolean = false,
    ) {
        if (ids.isEmpty()) return
        val resolvedSize = sizePx.coerceIn(1, IconRequest.MAX_SIZE_PX)
        withContext(prefetchDispatcher) {
            val privateSerial = privateProfile.value
            val requestedStyle = iconStyle.value
            val mask = if (shape == AppIconShape.System) IconMask.System else IconMask.None
            val kept = mutableMapOf<MemoryCache.Key, Bitmap>()
            for (id in ids.distinct()) {
                ensureActive()
                val shown = attemptIconLoad {
                    prefetchSingle(
                        id,
                        privateSerial,
                        requestedStyle,
                        resolvedSize,
                        shape,
                        mask,
                        palette,
                        revisionOf(id.packageName),
                    )
                }
                if (shown != null) kept[shown.first] = shown.second
            }
            if (keepForFirstScreen) firstScreenIcons.replaceWith(kept)
        }
    }

    @Suppress("LongParameterList")
    private suspend fun prefetchSingle(
        id: AppEntryId,
        privateSerial: Long?,
        requestedStyle: IconStyle,
        resolvedSize: Int,
        shape: AppIconShape,
        mask: IconMask,
        palette: IconGlyphTintPalette,
        currentRevision: Int,
    ): Pair<MemoryCache.Key, Bitmap>? {
        if (id.profileSerial == privateSerial || pipeline.isPrivateProfile(id.profileSerial)) return null
        val effectiveStyle = resolveStyleForPrefetch(id, requestedStyle, resolvedSize, shape) ?: return null
        val iconRequest = IconRequest(
            id = id,
            mask = mask,
            style = effectiveStyle,
            sizePx = resolvedSize,
            glyphTintPalette = palette,
            appIconShape = shape,
        )
        val key = MemoryCache.Key(iconRequest.cacheKey(), mapOf(REVISION_KEY to currentRevision.toString()))
        imageLoader.memoryCache?.get(key)?.let { cached ->
            return (cached.image as? BitmapImage)?.bitmap?.let {
                key to
                    it
            }
        }
        val imageRequest = iconImageRequest(
            context = context,
            id = id,
            revision = currentRevision,
            privateProfileSerial = privateSerial,
            mask = mask,
            style = effectiveStyle,
            glyphTintPalette = palette,
            appIconShape = shape,
        ).newBuilder()
            .size(resolvedSize, resolvedSize)
            .fetcherCoroutineContext(prefetchDispatcher)
            .build()
        val result = imageLoader.execute(imageRequest) as? SuccessResult ?: return null
        return (result.image as? BitmapImage)?.bitmap?.let { key to it }
    }

    override fun requestPrefetch(ids: List<AppEntryId>, sizePx: Int) {
        prefetchQueue.submitVisible(ids, sizePx)
    }

    override fun requestWarmup(ids: List<AppEntryId>, sizePx: Int) {
        prefetchQueue.submitWarmup(ids, sizePx)
    }

    private fun resolveStyleForPrefetch(
        id: AppEntryId,
        requestedStyle: IconStyle,
        sizePx: Int,
        shape: AppIconShape,
    ): IconStyle? {
        val kind = pipeline.kindOf(id, requestedStyle, sizePx = sizePx, shape = shape)
        if (kind != null) return requestedStyle
        if (requestedStyle == IconStyle.Monochrome) {
            val fallbackKind = pipeline.kindOf(id, IconStyle.Colour, sizePx = sizePx, shape = shape)
            if (fallbackKind != null) return IconStyle.Colour
        }
        return null
    }

    @Suppress("TooGenericExceptionCaught")
    private inline fun <T> attemptIconLoad(block: () -> T): T? = try {
        block()
    } catch (e: CancellationException) {
        throw e
    } catch (_: RuntimeException) {
        null
    } catch (_: OutOfMemoryError) {
        null
    }
}
