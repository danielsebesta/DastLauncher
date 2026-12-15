package dev.sebesta.dastlauncher.feature.home

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.model.PrivateSpace
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.core.testing.MainDispatcherRule
import dev.sebesta.dastlauncher.data.apps.PrivateSpaceActions
import dev.sebesta.dastlauncher.feature.home.data.FakeAppIndexRepository
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** The unlocked header's "Install apps" and "Settings" (app index spec rule 52) ask the system only while unlocked. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class HomePrivateSpaceViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val index = FakeAppIndexRepository()
    private val actions = RecordingPrivateSpaceActions()

    private fun withSpace(locked: Boolean) {
        val vault = PreviewData.entry("Vault", "V", ProfileKind.Private, PreviewData.PRIVATE_SERIAL)
        index.current.value = PreviewData.index.copy(
            privateSpace = PrivateSpace(
                serial = PreviewData.PRIVATE_SERIAL,
                isLocked = locked,
                isHiddenWhenLocked = null,
                entries = if (locked) emptyList() else listOf(vault),
            ),
        )
    }

    @Test
    fun installAndSettingsAskTheSystemOnlyWhileTheSpaceIsUnlocked() {
        withSpace(locked = false)
        val viewModel = testHomeViewModel(FakeSettingsRepository(), appIndex = index, privateSpaceActions = actions)
        val host = ApplicationProvider.getApplicationContext<Context>()

        viewModel.installPrivateApps(host)
        viewModel.openPrivateSpaceSettings(host)

        assertEquals(listOf(PreviewData.PRIVATE_SERIAL), actions.installs)
        assertEquals(1, actions.settingsOpens)

        withSpace(locked = true)
        viewModel.installPrivateApps(host)
        viewModel.openPrivateSpaceSettings(host)

        assertEquals(listOf(PreviewData.PRIVATE_SERIAL), actions.installs)
        assertEquals(1, actions.settingsOpens)
    }

    private class RecordingPrivateSpaceActions : PrivateSpaceActions {
        val installs = mutableListOf<Long>()
        var settingsOpens = 0

        override val offersSettings: Boolean = true

        override fun installApps(host: Context, profileSerial: Long): Boolean {
            installs += profileSerial
            return true
        }

        override fun openSettings(host: Context): Boolean {
            settingsOpens += 1
            return true
        }
    }
}
