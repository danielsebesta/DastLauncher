package dev.sebesta.dastlauncher.feature.settings.modes

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.nfc.NfcAdapter
import android.nfc.Tag
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.data.library.InMemoryModesStore
import dev.sebesta.dastlauncher.feature.settings.fakes.DoNotDisturbOff
import dev.sebesta.dastlauncher.feature.settings.fakes.FakeActiveFocusMode
import dev.sebesta.dastlauncher.feature.settings.fakes.FakeModesOverrideStore
import dev.sebesta.dastlauncher.feature.settings.fakes.FixedPauseSettings
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

@RunWith(RobolectricTestRunner::class)
internal class BindTagTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val store = InMemoryModesStore(listOf(LauncherMode("home", "Home", nfcTagId = "04a2b3c4")))
    private val nfc by lazy { shadowOf(NfcAdapter.getDefaultAdapter(composeRule.activity)) }

    @Before
    fun phoneHasNfc() {
        shadowOf(context.packageManager).setSystemFeature(PackageManager.FEATURE_NFC, true)
        nfc.setEnabled(true)
    }

    @Test
    fun theReaderRunsOnlyWhileTheTagIsAwaited() {
        openNewMode()
        assertFalse(nfc.isInReaderMode)

        tap("Bind tag…")
        composeRule.onNodeWithText("Hold the tag to your phone").assertIsDisplayed()
        assertTrue(nfc.isInReaderMode)

        tapInDialog("Cancel")
        assertFalse(nfc.isInReaderMode)
    }

    @Test
    fun aTagHeldToThePhoneIsBoundAndSavedWithTheMode() {
        openNewMode()
        tap("Bind tag…")

        hold(0x04, 0x11, 0x22, 0x33)

        assertFalse(nfc.isInReaderMode)
        composeRule.onNodeWithText("Tag bound").performScrollTo().assertIsDisplayed()
        tap("Save")
        assertEquals(mapOf("Home" to "04a2b3c4", "Work" to "04112233"), savedTags())
    }

    @Test
    fun aTagOfAnotherModeMovesToTheSavedOne() {
        openNewMode()
        tap("Bind tag…")

        hold(0x04, 0xa2, 0xb3, 0xc4)
        tap("Save")

        assertEquals(mapOf("Home" to null, "Work" to "04a2b3c4"), savedTags())
    }

    @Test
    fun aCardWithAChangingNumberIsRefusedAndTheWaitGoesOn() {
        openNewMode()
        tap("Bind tag…")

        hold(0x08, 0x11, 0x22, 0x33)

        composeRule.onNodeWithText("changes its number", substring = true).assertIsDisplayed()
        assertTrue(nfc.isInReaderMode)
    }

    @Test
    fun withNfcOffTheDialogLeadsToItsSettingsAndReadsOnceItIsOn() {
        nfc.setEnabled(false)
        openNewMode()
        tap("Bind tag…")
        composeRule.onNodeWithText("NFC is off").assertIsDisplayed()
        assertFalse(nfc.isInReaderMode)

        tapInDialog("NFC settings")
        assertEquals(Settings.ACTION_NFC_SETTINGS, shadowOf(composeRule.activity).nextStartedActivity.action)

        nfc.setEnabled(true)
        context.sendBroadcast(Intent(NfcAdapter.ACTION_ADAPTER_STATE_CHANGED))
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Hold the tag to your phone").assertIsDisplayed()
        assertTrue(nfc.isInReaderMode)
    }

    private fun openNewMode() {
        val viewModel = ModesViewModel(
            store,
            FakeModesOverrideStore(),
            FakeActiveFocusMode(),
            DoNotDisturbOff,
            FixedPauseSettings,
        )
        composeRule.setContent { DastLauncherTheme { ModesRoute(viewModel = viewModel, appsOf = { emptyList() }) } }
        tap("Add mode")
        composeRule.onNode(hasSetTextAction()).performTextInput("Work")
    }

    private fun tap(text: String) {
        composeRule.onNodeWithText(text).performScrollTo().performClick()
        composeRule.waitForIdle()
    }

    private fun tapInDialog(text: String) {
        composeRule.onNodeWithText(text).performClick()
        composeRule.waitForIdle()
    }

    private fun hold(vararg id: Int) {
        nfc.dispatchTagDiscovered(tag(id.map(Int::toByte).toByteArray()))
        composeRule.waitForIdle()
    }

    private fun tag(id: ByteArray): Tag {
        val create = Tag::class.java.methods.first { it.name == "createMockTag" }
        val arguments = create.parameterTypes.map { type ->
            when (type) {
                ByteArray::class.java -> id
                IntArray::class.java -> intArrayOf()
                Array<Bundle>::class.java -> emptyArray<Bundle>()
                else -> 0L
            }
        }
        return create.invoke(null, *arguments.toTypedArray()) as Tag
    }

    private fun savedTags(): Map<String, String?> =
        runBlocking { store.modes.first() }.associate { it.name to it.nfcTagId }
}
