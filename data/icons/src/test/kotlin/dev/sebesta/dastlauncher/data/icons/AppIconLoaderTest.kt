package dev.sebesta.dastlauncher.data.icons

import android.app.Application
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import androidx.test.core.app.ApplicationProvider
import coil3.request.ErrorResult
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.size.Size
import dev.sebesta.dastlauncher.core.datastore.LauncherSettingsStore
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.theme.LauncherFont
import dev.sebesta.dastlauncher.core.designsystem.theme.ThemeMode
import dev.sebesta.dastlauncher.core.gestures.GestureBindings
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.data.icons.symbols.IconGlyphTintPalette
import dev.sebesta.dastlauncher.data.settings.AppearanceSettings
import dev.sebesta.dastlauncher.data.settings.HomeSettings
import dev.sebesta.dastlauncher.data.settings.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class AppIconLoaderTest {
    private val context = ApplicationProvider.getApplicationContext<Application>()
    private val platform = FakeIconPlatform(defaultSizePx = 48, memoryClassMb = 1)
    private val pipeline = IconPipeline(platform)
    private val packPlatform = FakeIconPackPlatform()
    private val loader = platformLoader(platform, packPlatform)
    private val personal = AppEntryId("com.example.mail", "com.example.mail.Main", 0)
    private val work = personal.copy(profileSerial = 10)

    private fun request(id: AppEntryId, sizePx: Int = 48) =
        ImageRequest.Builder(context).data(id).size(Size(sizePx, sizePx)).build()

    @Test
    fun `an entry id is loaded through the fetcher and then served from memory`() = runTest {
        platform.icons[personal] = { ColorDrawable(Color.RED) }

        assertTrue(loader.imageLoader.execute(request(personal)) is SuccessResult)
        assertTrue(loader.imageLoader.execute(request(personal)) is SuccessResult)

        assertEquals(1, platform.loads.size)
    }

    @Test
    fun `an icon that is not there is an error and not a blank`() = runTest {
        assertTrue(loader.imageLoader.execute(request(personal)) is ErrorResult)
    }

    @Test
    fun `the memory cache is bounded by the budget`() = runTest {
        val cache = checkNotNull(loader.imageLoader.memoryCache)
        assertEquals(iconMemoryCacheBytes(memoryClassMb = 1, iconSizePx = 48), cache.maxSize)
    }

    @Test
    fun `the cache never grows past its budget however many icons are shown`() = runTest {
        val cache = checkNotNull(loader.imageLoader.memoryCache)
        repeat(1000) { index ->
            val id = AppEntryId("com.example.app$index", "Main", 0)
            platform.icons[id] = { ColorDrawable(Color.RED) }
            loader.imageLoader.execute(request(id))
        }
        assertTrue(cache.size <= cache.maxSize)
    }

    @Test
    fun `invalidating a profile drops its icons and leaves the others`() = runTest {
        listOf(personal, work).forEach { platform.icons[it] = { ColorDrawable(Color.RED) } }
        listOf(personal, work).forEach { loader.imageLoader.execute(request(it)) }
        platform.loads.clear()

        loader.invalidateProfile(profileSerial = 10)
        listOf(personal, work).forEach { loader.imageLoader.execute(request(it)) }

        assertEquals(listOf(work), platform.loads)
    }

    @Test
    fun `invalidating a package drops its icons in every profile`() = runTest {
        listOf(personal, work).forEach { platform.icons[it] = { ColorDrawable(Color.RED) } }
        listOf(personal, work).forEach { loader.imageLoader.execute(request(it)) }
        platform.loads.clear()

        loader.invalidatePackage("com.example.mail")
        listOf(personal, work).forEach { loader.imageLoader.execute(request(it)) }

        assertEquals(listOf(personal, work), platform.loads)
    }

    @Test
    fun `forgetting icons raises the revision so shown icons are asked for again`() = runTest {
        assertEquals(0, loader.revision.value)

        loader.invalidatePackage("com.example.mail")
        assertEquals(1, loader.revision.value)

        loader.invalidateProfile(profileSerial = 10)
        assertEquals(2, loader.revision.value)
    }

    @Test
    fun `updating one package leaves the shown icons of every other package in memory`() = runTest {
        val other = AppEntryId("com.example.maps", "com.example.maps.Main", 0)
        listOf(personal, other).forEach { platform.icons[it] = { ColorDrawable(Color.RED) } }
        loader.prefetchAsShown(listOf(personal, other), 48, AppIconShape.Circle, IconGlyphTintPalette.Untinted)

        loader.invalidatePackage("com.example.mail")

        assertEquals(0, loader.revisionOf("com.example.maps"))
        assertTrue(loader.revisionOf("com.example.mail") > 0)
        assertNotNull(
            loader.cachedBitmap(other, 48, AppIconShape.Circle, IconStyle.Monochrome, IconGlyphTintPalette.Untinted),
        )
        assertNull(
            loader.cachedBitmap(personal, 48, AppIconShape.Circle, IconStyle.Monochrome, IconGlyphTintPalette.Untinted),
        )
    }

    @Test
    fun `forgetting every icon raises the revision of every package`() = runTest {
        loader.invalidatePackage("com.example.mail")
        loader.invalidateProfile(profileSerial = 10)

        assertEquals(loader.revision.value, loader.revisionOf("com.example.maps"))
        assertEquals(loader.revision.value, loader.revisionOf("com.example.mail"))
    }

    @Test
    fun `icons fetched as shown are in memory for the shape and palette they are shown in`() = runTest {
        platform.icons[personal] = { ColorDrawable(Color.RED) }
        val palette = IconGlyphTintPalette.fromCompose(
            onPrimaryContainer = androidx.compose.ui.graphics.Color.Red,
            onSecondaryContainer = androidx.compose.ui.graphics.Color.Green,
            onTertiaryContainer = androidx.compose.ui.graphics.Color.Blue,
            onSurfaceVariant = androidx.compose.ui.graphics.Color.Gray,
        )

        loader.prefetchAsShown(listOf(personal), 48, AppIconShape.Squircle, palette)

        assertNotNull(loader.cachedBitmap(personal, 48, AppIconShape.Squircle, IconStyle.Monochrome, palette))
        assertNull(loader.cachedBitmap(personal, 48, AppIconShape.Circle, IconStyle.Monochrome, palette))
    }

    @Test
    fun `the first screen's icons outlive a cleared memory cache until memory is critical`() = runTest {
        platform.icons[personal] = { ColorDrawable(Color.RED) }
        loader.prefetchAsShown(
            listOf(personal),
            48,
            AppIconShape.Circle,
            IconGlyphTintPalette.Untinted,
            keepForFirstScreen = true,
        )

        checkNotNull(loader.imageLoader.memoryCache).clear()
        assertNotNull(
            loader.cachedBitmap(personal, 48, AppIconShape.Circle, IconStyle.Monochrome, IconGlyphTintPalette.Untinted),
        )

        loader.trimMemory(android.content.ComponentCallbacks2.TRIM_MEMORY_COMPLETE)
        assertNull(
            loader.cachedBitmap(personal, 48, AppIconShape.Circle, IconStyle.Monochrome, IconGlyphTintPalette.Untinted),
        )
    }

    @Test
    fun `updating an app forgets its kept first screen icon`() = runTest {
        platform.icons[personal] = { ColorDrawable(Color.RED) }
        loader.prefetchAsShown(
            listOf(personal),
            48,
            AppIconShape.Circle,
            IconGlyphTintPalette.Untinted,
            keepForFirstScreen = true,
        )

        loader.invalidatePackage("com.example.mail")
        checkNotNull(loader.imageLoader.memoryCache).clear()

        assertNull(
            loader.cachedBitmap(personal, 48, AppIconShape.Circle, IconStyle.Monochrome, IconGlyphTintPalette.Untinted),
        )
    }

    @Test
    fun `the monochrome style is a separate cache entry from the colour one`() = runTest {
        platform.icons[personal] = { ColorDrawable(Color.RED) }
        loader.imageLoader.execute(request(personal))
        loader.imageLoader.execute(
            ImageRequest.Builder(context).data(personal).size(Size(48, 48)).iconStyle(IconStyle.Monochrome).build(),
        )
        assertEquals(2, platform.loads.size)
    }

    @Test
    fun `changing the packs in use forgets finished icons and raises the revision`() = runTest {
        platform.icons[personal] = { ColorDrawable(Color.RED) }
        loader.imageLoader.execute(request(personal))
        platform.loads.clear()
        val settings = FakeLauncherSettingsStore()
        val packLoader = platformLoader(platform, FakeIconPackPlatform(), settings)

        settings.setIconPacks(listOf("pack.one"))

        assertTrue(packLoader.revision.value > 0)
    }

    @Test
    fun `theme changes forget finished icons`() = runTest {
        val settings = FakeLauncherSettingsStore()
        val appearance = FakeSettingsRepository()
        val themedLoader = platformLoader(platform, packPlatform, settings, appearance)
        val before = themedLoader.revision.value
        settings.setThemeMode(ThemeMode.Dark)
        assertTrue(themedLoader.revision.value > before)
    }

    @Test
    fun `choosing the original icons shows every app in its own colours`() = runTest {
        val appearance = FakeSettingsRepository()
        val loader = platformLoader(platform, packPlatform, settingsRepository = appearance)
        assertEquals(IconStyle.Monochrome, loader.shownStyle.value)

        appearance.setOriginalIcons(on = true)

        assertEquals(IconStyle.Colour, loader.shownStyle.value)
    }

    @Test
    fun `a throwing icon is isolated during kind lookup and prefetch`() = runTest {
        val broken = AppEntryId("com.example.broken", "com.example.broken.Main", 0)
        platform.icons[broken] = { throw IllegalStateException("corrupt drawable") }
        platform.icons[personal] = { ColorDrawable(Color.RED) }

        assertNull(loader.kindOf(broken, IconStyle.Monochrome))

        loader.prefetchAsShown(
            ids = listOf(broken, personal),
            sizePx = 48,
            shape = AppIconShape.Circle,
            palette = IconGlyphTintPalette.Untinted,
            keepForFirstScreen = true,
        )

        assertNotNull(
            loader.cachedBitmap(personal, 48, AppIconShape.Circle, IconStyle.Monochrome, IconGlyphTintPalette.Untinted),
        )
    }

    @Test
    fun `the kind and the badge come from the pipeline`() = runTest {
        platform.icons[work] = { ColorDrawable(Color.RED) }
        platform.badgedProfiles += 10
        assertEquals(AppIconKind.Legacy, loader.kindOf(work))
        assertEquals(24, loader.profileBadge(10)?.width)
        assertEquals(null, loader.profileBadge(0))
    }
}

private fun platformLoader(
    platform: FakeIconPlatform,
    packPlatform: FakeIconPackPlatform,
    settings: FakeLauncherSettingsStore = FakeLauncherSettingsStore(),
    settingsRepository: FakeSettingsRepository = FakeSettingsRepository(),
): PlatformAppIconLoader {
    val context = ApplicationProvider.getApplicationContext<Application>()
    val packSource = IconPackSource(packPlatform, Dispatchers.Unconfined)
    val pipeline = IconPipeline(platform, packSource)
    return PlatformAppIconLoader(
        context = context,
        pipeline = pipeline,
        imageLoader = createIconImageLoader(context, pipeline, platform, Dispatchers.Unconfined),
        dispatcher = Dispatchers.Unconfined,
        packSource = packSource,
        packPlatform = packPlatform,
        hostConfiguration = IconHostConfiguration(context),
        wallpaperAccentStamp = WallpaperAccentStamp(context),
        settingsStore = settings,
        iconChoices = FakePerAppIconChoiceRepository(),
        settingsRepository = settingsRepository,
        scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined),
    )
}

private class FakeLauncherSettingsStore : LauncherSettingsStore {
    private val packs = MutableStateFlow<List<String>>(emptyList())
    private val respectDoNotDisturbState = MutableStateFlow(true)
    private val systemFont = MutableStateFlow(false)

    override val iconPacks: Flow<List<String>> = packs

    override suspend fun setIconPacks(ordered: List<String>) {
        packs.value = ordered.distinct()
    }

    override val respectDoNotDisturb: Flow<Boolean> = respectDoNotDisturbState

    override suspend fun setRespectDoNotDisturb(respect: Boolean) {
        respectDoNotDisturbState.value = respect
    }

    private val themeModeState = MutableStateFlow(ThemeMode.System)

    override val themeMode: Flow<ThemeMode> = themeModeState

    override suspend fun setThemeMode(mode: ThemeMode) {
        themeModeState.value = mode
    }

    private val shape = MutableStateFlow<String?>(null)

    override val iconShape: Flow<String?> = shape

    override suspend fun setIconShape(key: String) {
        shape.value = key
    }

    override val useSystemFont: Flow<Boolean> = systemFont

    override suspend fun setUseSystemFont(value: Boolean) {
        systemFont.value = value
    }
}

private class FakeSettingsRepository : SettingsRepository {
    private val appearanceState = MutableStateFlow(AppearanceSettings())

    override val appearance: StateFlow<AppearanceSettings> = appearanceState

    override suspend fun setOriginalIcons(on: Boolean) {
        appearanceState.value = appearanceState.value.copy(originalIcons = on)
    }
    override val home: Flow<HomeSettings> = MutableStateFlow(HomeSettings())
    override val gestures: Flow<GestureBindings> = MutableStateFlow(GestureBindings.Defaults)

    override suspend fun setTheme(theme: ThemeMode) = Unit

    override suspend fun setPitchBlack(on: Boolean) = Unit

    override suspend fun setWallpaperDim(percent: Int) = Unit

    override suspend fun setIconShape(shape: AppIconShape) = Unit

    override suspend fun setFont(font: LauncherFont) = Unit

    override suspend fun setThumbSide(side: ThumbSide) = Unit

    override suspend fun setShowFavouriteLabels(on: Boolean) = Unit

    override suspend fun setShowRail(on: Boolean) = Unit

    override suspend fun setTickPerLetter(on: Boolean) = Unit

    override suspend fun setUsageBasedHomeOrder(showSuggestions: Boolean, sortWithinSectionByUsage: Boolean) = Unit

    override suspend fun setGestures(bindings: GestureBindings) = Unit
}
