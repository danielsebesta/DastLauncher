package dev.sebesta.dastlauncher.icons

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.datastore.LauncherSettingsStore
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.theme.ThemeMode
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.testing.MainDispatcherRule
import dev.sebesta.dastlauncher.data.apps.AppIndexRepository
import dev.sebesta.dastlauncher.data.apps.PackageChange
import dev.sebesta.dastlauncher.data.apps.ProfilePauseResult
import dev.sebesta.dastlauncher.data.icons.AppIconLoader
import dev.sebesta.dastlauncher.data.icons.PreviewAppIconLoader
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class IconsViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val index = ChangingIndex()
    private val settings = FakeLauncherSettingsStore()
    private val loader = RecordingLoader(PreviewAppIconLoader(ApplicationProvider.getApplicationContext<Application>()))

    private class ChangingIndex : AppIndexRepository {
        val changes = MutableSharedFlow<PackageChange>(extraBufferCapacity = 8)

        override val index: StateFlow<AppIndex> = MutableStateFlow(AppIndex.Loading)
        override val packageChanges: Flow<PackageChange> = changes

        override fun refresh() = Unit

        override fun recheckPackage(packageName: String, profileSerial: Long) = Unit

        override fun markLaunched(id: AppEntryId) = Unit

        override suspend fun setProfilePaused(profileSerial: Long, paused: Boolean) = ProfilePauseResult.Requested
    }

    private class FakeLauncherSettingsStore : LauncherSettingsStore {
        private val packs = MutableStateFlow<List<String>>(emptyList())
        private val shape = MutableStateFlow<String?>(null)

        override val iconPacks: Flow<List<String>> = packs
        override val iconShape: Flow<String?> = shape
        override val themeMode: Flow<ThemeMode> = MutableStateFlow(ThemeMode.System)
        override val respectDoNotDisturb: Flow<Boolean> = MutableStateFlow(true)
        override val useSystemFont: Flow<Boolean> = MutableStateFlow(false)

        override suspend fun setIconPacks(ordered: List<String>) {
            packs.value = ordered
        }

        override suspend fun setIconShape(key: String) {
            shape.value = key
        }

        override suspend fun setUseSystemFont(value: Boolean) = Unit

        override suspend fun setRespectDoNotDisturb(respect: Boolean) = Unit

        override suspend fun setThemeMode(mode: ThemeMode) = Unit

        override val originalIcons: Flow<Boolean> = flowOf(false)

        override suspend fun setOriginalIcons(on: Boolean) = Unit

        override val notificationRules: Flow<Set<String>> = flowOf(emptySet())

        override suspend fun updateNotificationRules(transform: (Set<String>) -> Set<String>) = Unit

        override val pitchBlack: Flow<Boolean> = flowOf(false)

        override suspend fun setPitchBlack(on: Boolean) = Unit

        override val homeBlockOffsetDp: Flow<Int> = flowOf(LauncherSettingsStore.DEFAULT_HOME_BLOCK_OFFSET_DP)

        override suspend fun setHomeBlockOffsetDp(offsetDp: Int) = Unit
    }

    private class RecordingLoader(private val delegate: AppIconLoader) : AppIconLoader by delegate {
        val forgottenPackages = mutableListOf<String>()
        val forgottenProfiles = mutableListOf<Long>()

        override fun invalidatePackage(packageName: String) {
            forgottenPackages += packageName
        }

        override fun invalidateProfile(profileSerial: Long) {
            forgottenProfiles += profileSerial
        }
    }

    @Test
    fun theIconsOfEveryPackageTheIndexReadAgainAreForgotten() = runTest {
        IconsViewModel(index, loader, settings)

        index.changes.emit(PackageChange(profileSerial = 0, packageName = "org.mail"))
        index.changes.emit(PackageChange(profileSerial = 10, packageName = "org.chat"))

        assertEquals(listOf("org.mail", "org.chat"), loader.forgottenPackages)
    }

    @Test
    fun nothingIsForgottenWhileNothingChanges() = runTest {
        IconsViewModel(index, loader, settings)

        assertTrue(loader.forgottenPackages.isEmpty())
        assertTrue(loader.forgottenProfiles.isEmpty())
    }

    @Test
    fun screensGetTheLoaderTheViewModelWatchesWith() {
        val viewModel = IconsViewModel(index, loader, settings)

        assertEquals(loader, viewModel.loader)
    }

    @Test
    fun iconsAreCutToTheDeviceMaskUntilTheUserChoosesAShape() = runTest {
        assertEquals(AppIconShape.System, IconsViewModel(index, loader, settings).shape.value)
    }

    @Test
    fun theChosenShapeReachesTheScreens() = runTest(UnconfinedTestDispatcher()) {
        val viewModel = IconsViewModel(index, loader, settings)

        settings.setIconShape(AppIconShape.Cookie7.key)

        assertEquals(AppIconShape.Cookie7, viewModel.shape.value)
    }

    @Test
    fun aShapeThisVersionDoesNotKnowFallsBackToTheDeviceMask() = runTest(UnconfinedTestDispatcher()) {
        val viewModel = IconsViewModel(index, loader, settings)

        settings.setIconShape("shape_from_a_later_version")

        assertEquals(AppIconShape.System, viewModel.shape.value)
    }
}
