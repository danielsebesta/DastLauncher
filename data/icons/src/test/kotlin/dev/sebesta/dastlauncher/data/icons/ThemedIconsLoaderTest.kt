package dev.sebesta.dastlauncher.data.icons

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.datastore.LauncherSettingsStore
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.theme.LauncherFont
import dev.sebesta.dastlauncher.core.designsystem.theme.ThemeMode
import dev.sebesta.dastlauncher.core.gestures.GestureBindings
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
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The production loader follows the stored themed-icons switch: every shown icon asks again in the other style
 * when it changes, with no forgetting needed because the style is part of each icon's cache key.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ThemedIconsLoaderTest {
    private val context = ApplicationProvider.getApplicationContext<Application>()
    private val platform = FakeIconPlatform(defaultSizePx = 48, memoryClassMb = 1)
    private val pipeline = IconPipeline(platform)
    private val settings = FakeSettingsRepository()

    private fun loader(): PlatformAppIconLoader {
        val packPlatform = FakeIconPackPlatform()
        val packSource = IconPackSource(packPlatform, Dispatchers.Unconfined)
        val wired = IconPipeline(platform, packSource)
        return PlatformAppIconLoader(
            context = context,
            pipeline = wired,
            imageLoader = createIconImageLoader(context, wired, platform, Dispatchers.Unconfined),
            dispatcher = Dispatchers.Unconfined,
            packSource = packSource,
            packPlatform = packPlatform,
            hostConfiguration = IconHostConfiguration(context),
            wallpaperAccentStamp = WallpaperAccentStamp(context),
            settingsStore = FakeLauncherSettingsStore(),
            iconChoices = FakePerAppIconChoiceRepository(),
            settingsRepository = settings,
            scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined),
        )
    }

    @Test
    fun themedIconsStartOffAndFollowTheStoredSwitch() = runTest {
        val loader = loader()

        assertEquals(false, loader.themedIcons.value)

        settings.setThemedIcons(on = true)

        assertEquals(true, loader.themedIcons.value)

        settings.setThemedIcons(on = false)

        assertEquals(false, loader.themedIcons.value)
    }

    @Test
    fun aPreviewLoaderStartsInTheStyleItWasGiven() {
        assertEquals(false, PreviewAppIconLoader(context).themedIcons.value)
        assertEquals(true, PreviewAppIconLoader(context, themedOn = true).themedIcons.value)
    }

    /** Holds the appearance in memory, so a test can flip the themed switch the way settings would. */
    private class FakeSettingsRepository : SettingsRepository {
        private val appearanceState = MutableStateFlow(AppearanceSettings())

        override val appearance: StateFlow<AppearanceSettings> = appearanceState
        override val home: Flow<HomeSettings> = MutableStateFlow(HomeSettings())
        override val gestures: Flow<GestureBindings> = MutableStateFlow(GestureBindings.Defaults)

        override suspend fun setTheme(theme: ThemeMode) = Unit

        override suspend fun setAccent(accent: AccentSource) = Unit

        override suspend fun setPitchBlack(on: Boolean) = Unit

        override suspend fun setWallpaperDim(percent: Int) = Unit

        override suspend fun setIconShape(shape: AppIconShape) = Unit

        override suspend fun setFont(font: LauncherFont) = Unit

        override suspend fun setThemedIcons(on: Boolean) {
            appearanceState.value = appearanceState.value.copy(themedIcons = on)
        }

        override suspend fun setThumbSide(side: ThumbSide) = Unit

        override suspend fun setShowFavouriteLabels(on: Boolean) = Unit

        override suspend fun setShowRail(on: Boolean) = Unit

        override suspend fun setTickPerLetter(on: Boolean) = Unit

        override suspend fun setUsageBasedHomeOrder(showSuggestions: Boolean, sortWithinSectionByUsage: Boolean) =
            Unit

        override suspend fun setGestures(bindings: GestureBindings) = Unit
    }

    private class FakeLauncherSettingsStore : LauncherSettingsStore {
        private val packs = MutableStateFlow<List<String>>(emptyList())
        private val respectDoNotDisturbState = MutableStateFlow(true)
        private val systemFont = MutableStateFlow(false)
        private val shape = MutableStateFlow<String?>(null)

        override val iconPacks: Flow<List<String>> = packs

        override suspend fun setIconPacks(ordered: List<String>) {
            packs.value = ordered.distinct()
        }

        override val respectDoNotDisturb: Flow<Boolean> = respectDoNotDisturbState

        override suspend fun setRespectDoNotDisturb(respect: Boolean) {
            respectDoNotDisturbState.value = respect
        }

        override val themeMode: Flow<ThemeMode> = MutableStateFlow(ThemeMode.System)

        override suspend fun setThemeMode(mode: ThemeMode) = Unit

        override val iconShape: Flow<String?> = shape

        override suspend fun setIconShape(key: String) {
            shape.value = key
        }

        override val useSystemFont: Flow<Boolean> = systemFont

        override suspend fun setUseSystemFont(value: Boolean) {
            systemFont.value = value
        }
    }
}
