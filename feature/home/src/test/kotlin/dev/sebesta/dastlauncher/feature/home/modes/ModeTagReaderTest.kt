package dev.sebesta.dastlauncher.feature.home.modes

import android.content.Context
import android.content.pm.PackageManager
import android.nfc.NfcAdapter
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.lifecycle.Lifecycle
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.common.DoNotDisturbSource
import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.data.library.InMemoryModesStore
import dev.sebesta.dastlauncher.data.settings.ModesOverrideStore
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

@RunWith(RobolectricTestRunner::class)
class ModeTagReaderTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val modes = InMemoryModesStore()
    private val controller = ModeLifecycleController(context, modes, NoManualMode, DoNotDisturbSource.AlwaysOff)
    private val plain = LauncherMode("work", "Work")
    private val tagged = LauncherMode("home", "Home", nfcTagId = "04a2")
    private val nfc by lazy { shadowOf(NfcAdapter.getDefaultAdapter(composeRule.activity)) }

    @Before
    fun nfcIsOn() {
        shadowOf(context.packageManager).setSystemFeature(PackageManager.FEATURE_NFC, true)
        nfc.setEnabled(true)
    }

    @Test
    fun `home leaves the reader alone while no mode uses a tag`() {
        store(plain)

        showHome()

        assertFalse(nfc.isInReaderMode)
    }

    @Test
    fun `home reads tags while a mode uses one`() {
        store(plain, tagged)

        showHome()

        assertTrue(nfc.isInReaderMode)
    }

    @Test
    fun `the reader follows a mode that gains and loses its tag`() {
        store(plain)
        showHome()

        store(plain, tagged)
        composeRule.waitForIdle()
        assertTrue(nfc.isInReaderMode)

        store(plain)
        composeRule.waitForIdle()
        assertFalse(nfc.isInReaderMode)
    }

    @Test
    fun `the reader stops when home is left and starts again on return`() {
        store(tagged)
        showHome()

        composeRule.activityRule.scenario.moveToState(Lifecycle.State.STARTED)
        assertFalse(nfc.isInReaderMode)

        composeRule.activityRule.scenario.moveToState(Lifecycle.State.RESUMED)
        composeRule.waitForIdle()
        assertTrue(nfc.isInReaderMode)
    }

    private fun store(vararg next: LauncherMode) {
        runBlocking { modes.replaceAll(next.toList()) }
    }

    private fun showHome() {
        val viewModel = ModeLifecycleViewModel(controller)
        composeRule.setContent { ModeLifecycleEffect(viewModel = viewModel) }
        composeRule.waitForIdle()
    }

    private object NoManualMode : ModesOverrideStore {
        override val manualModeId = flowOf<String?>(null)

        override suspend fun setManualModeId(modeId: String?) = Unit
    }
}
