package dev.sebesta.dastlauncher.feature.settings.modes

import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTextInput
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.ModeEntry
import dev.sebesta.dastlauncher.core.model.ProfileKind
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "en-w360dp-h800dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class DistractingAppsTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val apps = listOf(
        app("Calendar", "com.example.calendar"),
        app("TikTok", "com.ss.android.ugc.trill"),
        app("WhatsApp", "com.whatsapp"),
        app("YouTube", "com.google.android.youtube"),
    )

    @Test
    fun messagingAppsAreSuggestedButNotHiddenAtTheStart() {
        assertEquals(listOf("TikTok", "WhatsApp", "YouTube"), DistractingApps.suggestedFrom(apps).map { it.label })
        assertEquals(
            listOf("com.ss.android.ugc.trill", "com.google.android.youtube"),
            DistractingApps.hiddenAtStartFrom(apps).map { it.packageName },
        )
    }

    @Test
    fun onlyTheListOfHiddenAppsSuggestsDistractingOnes() {
        assertEquals(emptyList<ModeAppOption>(), ModeAppList.Favourites.suggestedFrom(apps))
    }

    @Test
    fun thePickerPutsDistractingAppsFirstAndNamesEachAppOnce() {
        show()

        composeRule.onNodeWithText("Often distracting").assertExists()
        composeRule.onNodeWithText("Other apps").assertExists()
        composeRule.onNodeWithText("TikTok").assertIsOn()
        composeRule.onNodeWithText("WhatsApp").assertIsOff()
        composeRule.onNodeWithText("Calendar").assertIsOff()
    }

    @Test
    fun aSearchLooksThroughEveryAppWithoutHeadings() {
        show()

        composeRule.onNodeWithText("Search apps").performTextInput("tik")

        composeRule.onNodeWithText("TikTok").assertExists()
        composeRule.onNodeWithText("Often distracting").assertDoesNotExist()
        composeRule.onNodeWithText("Calendar").assertDoesNotExist()
    }

    private fun show() = composeRule.setContent {
        DastLauncherTheme {
            ModeAppsContent(
                title = "Hidden in this mode",
                apps = apps,
                chosen = DistractingApps.hiddenAtStartFrom(apps),
                onToggle = { _, _ -> },
                suggested = DistractingApps.suggestedFrom(apps),
            )
        }
    }

    private fun app(label: String, packageName: String) = ModeAppOption(
        id = AppEntryId(packageName, "Main", profileSerial = 0L),
        label = label,
        entry = ModeEntry(packageName, "Main", ProfileKind.Personal),
    )
}
