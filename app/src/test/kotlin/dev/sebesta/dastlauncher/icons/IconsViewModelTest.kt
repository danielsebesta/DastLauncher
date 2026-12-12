package dev.sebesta.dastlauncher.icons

import android.app.Application
import androidx.test.core.app.ApplicationProvider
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
        IconsViewModel(index, loader)

        index.changes.emit(PackageChange(profileSerial = 0, packageName = "org.mail"))
        index.changes.emit(PackageChange(profileSerial = 10, packageName = "org.chat"))

        assertEquals(listOf("org.mail", "org.chat"), loader.forgottenPackages)
    }

    @Test
    fun nothingIsForgottenWhileNothingChanges() = runTest {
        IconsViewModel(index, loader)

        assertTrue(loader.forgottenPackages.isEmpty())
        assertTrue(loader.forgottenProfiles.isEmpty())
    }

    @Test
    fun screensGetTheLoaderTheViewModelWatchesWith() {
        val viewModel = IconsViewModel(index, loader)

        assertEquals(loader, viewModel.loader)
    }
}
