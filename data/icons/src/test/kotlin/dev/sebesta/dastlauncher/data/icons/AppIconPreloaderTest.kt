package dev.sebesta.dastlauncher.data.icons

import android.app.Application
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import androidx.test.core.app.ApplicationProvider
import coil3.request.ImageRequest
import coil3.size.Size
import dev.sebesta.dastlauncher.core.datastore.LauncherSettingsStore
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.theme.LauncherFont
import dev.sebesta.dastlauncher.core.designsystem.theme.ThemeMode
import dev.sebesta.dastlauncher.core.gestures.GestureBindings
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.data.settings.AccentSource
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
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class AppIconPreloaderTest {
    @get:Rule
    val tempFolder = TemporaryFolder()

    private val context = ApplicationProvider.getApplicationContext<Application>()
    private val personal = AppEntryId("com.example.mail", "com.example.mail.Main", profileSerial = 0)
    private val work = personal.copy(profileSerial = 10)
    private val privateApp = personal.copy(profileSerial = 11)

    @Test
    fun `prefetch populates disk and memory caches and skips private profile`() = runTest {
        val dir = tempFolder.newFolder("icons-prefetch")
        val platform = FakeIconPlatform(defaultSizePx = 48, memoryClassMb = 16).apply {
            icons[personal] = { ColorDrawable(Color.RED) }
            icons[work] = { ColorDrawable(Color.BLUE) }
            icons[privateApp] = { ColorDrawable(Color.GREEN) }
        }
        val guard = PrivateProfileGuard(platform)
        val diskCache = IconDiskCache(dir, isPrivateProfile = guard::isPrivate)
        val packSource = IconPackSource(FakeIconPackPlatform(), Dispatchers.Unconfined)
        val pipeline = IconPipeline(
            platform = platform,
            packSource = packSource,
            diskCache = diskCache,
            privateProfileGuard = guard,
        )
        val loader = PlatformAppIconLoader(
            context = context,
            pipeline = pipeline,
            imageLoader = createIconImageLoader(context, pipeline, platform, Dispatchers.Unconfined, diskCache),
            dispatcher = Dispatchers.Unconfined,
            packSource = packSource,
            packPlatform = FakeIconPackPlatform(),
            hostConfiguration = IconHostConfiguration(context),
            wallpaperAccentStamp = WallpaperAccentStamp(context),
            settingsStore = PreloaderFakeSettingsStore(),
            iconChoices = FakePerAppIconChoiceRepository(),
            settingsRepository = PreloaderFakeSettingsRepository(),
            scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined),
            prefetchDispatcher = Dispatchers.Unconfined,
        )
        loader.setPrivateProfileSerial(11L)

        loader.prefetch(listOf(personal, work, privateApp), sizePx = 48)

        assertTrue(diskCache.totalSizeBytes() > 0L)
        assertNotNull(loader.cachedKindOf(personal, IconStyle.Colour))
        assertNotNull(
            "The bitmap and kind are both available synchronously before composition draws",
            loader.cachedBitmap(
                personal,
                sizePx = 48,
                shape = AppIconShape.System,
                style = IconStyle.Colour,
                palette = dev.sebesta.dastlauncher.data.icons.symbols.IconGlyphTintPalette.Untinted,
            ),
        )
        assertNotNull(loader.cachedKindOf(work, IconStyle.Colour))
        assertNull(loader.cachedKindOf(privateApp, IconStyle.Colour))

        // Serving personal and work from Coil hits memory cache without re-invoking platform.loadIcon.
        platform.loads.clear()
        val requestPersonal = ImageRequest.Builder(context)
            .data(personal)
            .size(Size(48, 48))
            .iconMask(IconMask.System)
            .iconStyle(IconStyle.Colour)
            .appIconShape(AppIconShape.System)
            .memoryCacheKeyExtra(REVISION_KEY, loader.revision.value.toString())
            .build()
        loader.imageLoader.execute(requestPersonal)
        assertEquals(emptyList<AppEntryId>(), platform.loads)
    }
}

private class PreloaderFakeSettingsStore : LauncherSettingsStore {
    override val iconPacks: Flow<List<String>> = MutableStateFlow(emptyList())
    override val respectDoNotDisturb: Flow<Boolean> = MutableStateFlow(true)
    override val themeMode: Flow<ThemeMode> = MutableStateFlow(ThemeMode.System)
    override val iconShape: Flow<String?> = MutableStateFlow(null)
    override val useSystemFont: Flow<Boolean> = MutableStateFlow(false)

    override suspend fun setIconPacks(ordered: List<String>) = Unit

    override suspend fun setRespectDoNotDisturb(respect: Boolean) = Unit

    override suspend fun setThemeMode(mode: ThemeMode) = Unit

    override suspend fun setIconShape(key: String) = Unit

    override suspend fun setUseSystemFont(value: Boolean) = Unit
}

private class PreloaderFakeSettingsRepository : SettingsRepository {
    override val appearance: StateFlow<AppearanceSettings> = MutableStateFlow(AppearanceSettings())
    override val home: Flow<HomeSettings> = MutableStateFlow(HomeSettings())
    override val gestures: Flow<GestureBindings> = MutableStateFlow(GestureBindings.Defaults)

    override suspend fun setTheme(theme: ThemeMode) = Unit

    override suspend fun setAccent(accent: AccentSource) = Unit

    override suspend fun setPitchBlack(on: Boolean) = Unit

    override suspend fun setWallpaperDim(percent: Int) = Unit

    override suspend fun setIconShape(shape: AppIconShape) = Unit

    override suspend fun setFont(font: LauncherFont) = Unit

    override suspend fun setThemedIcons(on: Boolean) = Unit

    override suspend fun setThumbSide(side: ThumbSide) = Unit

    override suspend fun setShowFavouriteLabels(on: Boolean) = Unit

    override suspend fun setShowRail(on: Boolean) = Unit

    override suspend fun setTickPerLetter(on: Boolean) = Unit

    override suspend fun setUsageBasedHomeOrder(showSuggestions: Boolean, sortWithinSectionByUsage: Boolean) = Unit

    override suspend fun setGestures(bindings: GestureBindings) = Unit
}
