package dev.sebesta.dastlauncher.data.icons

import android.content.Context
import android.graphics.Bitmap
import coil3.BitmapImage
import coil3.ImageLoader
import coil3.memory.MemoryCache
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.sebesta.dastlauncher.core.common.DefaultDispatcher
import dev.sebesta.dastlauncher.core.common.IoDispatcher
import dev.sebesta.dastlauncher.core.datastore.LauncherSettingsStore
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.icons.choice.PerAppIconChoiceRepository
import dev.sebesta.dastlauncher.data.icons.symbols.IconGlyphTintPalette
import dev.sebesta.dastlauncher.data.settings.SettingsRepository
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
    AppIconPreloader {
    private val forgotten = MutableStateFlow(0)
    private val privateProfile = MutableStateFlow<Long?>(null)
    private val themed = MutableStateFlow(false)
    private val currentShape = AtomicReference(AppIconShape.System)
    private val currentPalette = AtomicReference(IconGlyphTintPalette.Untinted)
    private val prefetchScope = CoroutineScope(SupervisorJob() + prefetchDispatcher)
    private val prefetchQueue = LatestIconPrefetchQueue(prefetchScope, ::prefetch)

    override val revision: StateFlow<Int> = forgotten.asStateFlow()

    override val privateProfileSerial: StateFlow<Long?> = privateProfile.asStateFlow()

    override val themedIcons: StateFlow<Boolean> = themed.asStateFlow()

    override val preloader: AppIconPreloader = this

    init {
        // The packs in use come from the settings store; a finished refresh forgets every finished icon, because
        // any of them may have been drawn from the pack that just changed.
        scope.launch { settingsStore.iconPacks.collect { packs -> packSource.setActivePacks(packs) } }
        scope.launch {
            settingsStore.iconShape.collect { key ->
                currentShape.set(AppIconShape.fromKey(key))
            }
        }
        // The themed switch likewise: shown icons follow it, and the style is part of their cache keys, so a
        // switch needs no forgetting - the other style is simply another entry.
        scope.launch {
            settingsRepository.appearance.collect { appearance ->
                themed.value = appearance.themedIcons
                pipeline.setMaterialSymbolsDefault(appearance.materialSymbolsDefault)
                pipeline.setTweaks(appearance.iconTweaks)
                pipeline.setUnknownAppIconFallback(appearance.unknownAppIconFallback)
            }
        }
        // A per-app icon choice changes one icon: forget only that entry's finished bitmaps and kind, then
        // bump the revision so rows on screen ask again. Without this the memory cache kept serving the old
        // icon and a tap in the picker looked like it saved nothing.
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
                forgotten.update { it + 1 }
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
                // The stamp also emits on wallpaper-colour changes, so themed icons drawn under the old
                // wallpaper's accent are forgotten as soon as the wallpaper does.
                wallpaperAccentStamp.changes(),
            ) { mode, appearance, accentStamp ->
                val host = context.resources.configuration
                val effective = IconThemeConfiguration.effective(host, mode)
                hostConfiguration.update(effective)
                IconThemeConfiguration.appearanceKey(appearance, accentStamp)
            }.distinctUntilChanged().drop(1).collect { _ ->
                packPlatform.forgetAll()
                forgetFinishedIcons()
            }
        }
    }

    internal fun updateGlyphTintPalette(palette: IconGlyphTintPalette) {
        currentPalette.set(palette)
    }

    private fun forgetFinishedIcons() {
        pipeline.forgetAllKinds()
        imageLoader.memoryCache?.clear()
        forgotten.update { value -> value + 1 }
    }

    override fun setPrivateProfileSerial(serial: Long?) {
        privateProfile.value = serial
        pipeline.setPrivateProfileSerial(serial)
    }

    override suspend fun kindOf(id: AppEntryId, style: IconStyle): AppIconKind? {
        pipeline.cachedKindOf(id, style)?.let { return it }
        return withContext(dispatcher) {
            pipeline.kindOf(id, style, shape = currentShape.get())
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
        val key = MemoryCache.Key(request.cacheKey(), mapOf(REVISION_KEY to revision.value.toString()))
        return (cache[key]?.image as? BitmapImage)?.bitmap
    }

    override suspend fun profileBadge(profileSerial: Long): Bitmap? =
        withContext(dispatcher) { pipeline.profileBadge(profileSerial) }

    override fun invalidatePackage(packageName: String) {
        pipeline.forgetPackage(packageName)
        imageLoader.removeFromMemoryCache { it.isKeyOfPackage(packageName) }
        packSource.invalidate(packageName)
        forgotten.update { it + 1 }
    }

    override fun invalidateProfile(profileSerial: Long) {
        pipeline.forgetProfile(profileSerial)
        imageLoader.removeFromMemoryCache { it.isKeyOfProfile(profileSerial) }
        forgotten.update { it + 1 }
    }

    override suspend fun prefetch(ids: List<AppEntryId>, sizePx: Int) {
        if (ids.isEmpty()) return
        val resolvedSize = sizePx.coerceIn(1, IconRequest.MAX_SIZE_PX)
        withContext(prefetchDispatcher) {
            val privateSerial = privateProfile.value
            val requestedStyle = if (themed.value) IconStyle.Monochrome else IconStyle.Colour
            val shape = currentShape.get()
            val mask = if (shape == AppIconShape.System) IconMask.System else IconMask.None
            val palette = currentPalette.get()
            val currentRevision = forgotten.value
            for (id in ids.distinct()) {
                ensureActive()
                prefetchSingle(id, privateSerial, requestedStyle, resolvedSize, shape, mask, palette, currentRevision)
            }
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
    ) {
        if (id.profileSerial == privateSerial || pipeline.isPrivateProfile(id.profileSerial)) return
        val effectiveStyle = resolveStyleForPrefetch(id, requestedStyle, resolvedSize, shape) ?: return
        val iconRequest = IconRequest(
            id = id,
            mask = mask,
            style = effectiveStyle,
            sizePx = resolvedSize,
            glyphTintPalette = palette,
            appIconShape = shape,
        )
        if (isInMemoryCache(iconRequest, currentRevision)) return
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
        imageLoader.execute(imageRequest)
    }

    override fun requestPrefetch(ids: List<AppEntryId>, sizePx: Int) {
        prefetchQueue.submit(ids, sizePx)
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

    private fun isInMemoryCache(request: IconRequest, revision: Int): Boolean {
        val cache = imageLoader.memoryCache ?: return false
        val key = MemoryCache.Key(request.cacheKey(), mapOf(REVISION_KEY to revision.toString()))
        return cache[key] != null
    }
}
