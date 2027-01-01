package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.model.LauncherModes
import dev.sebesta.dastlauncher.core.model.ModeActivation
import dev.sebesta.dastlauncher.core.model.ModeAutomation
import dev.sebesta.dastlauncher.feature.home.ModeOption
import dev.sebesta.dastlauncher.feature.home.ModeSwitcherState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDate
import java.time.ZoneId

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "en-rUS-w360dp-h640dp-xhdpi")
class ModeSwitcherEndTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun aTimerSaysWhenItEndsAndNotThatItStays() {
        show(LocalDate.now().atTime(14, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli())

        compose.onNodeWithText("Active until 2:00", substring = true).assertExists()
        compose.onNodeWithText("Pinned until", substring = true).assertDoesNotExist()
    }

    @Test
    fun aPinnedModeStaysUntilItIsChanged() {
        show(endsAt = null)

        compose.onNodeWithText("Pinned until you change it", substring = true).assertExists()
    }

    @Test
    fun followingIsOfferedOnlyWhenSomethingSwitchesModes() {
        show(endsAt = null)

        compose.onNodeWithText("No mode").assertExists()
        compose.onNodeWithText("Follow", substring = true).assertDoesNotExist()
    }

    @Test
    fun modesTiedToDoNotDisturbKeepTheWayBack() {
        show(endsAt = null, automation = ModeAutomation.DoNotDisturb)

        compose.onNodeWithText("Follow Do Not Disturb").assertExists()
    }

    @Test
    fun noModeStaysChosenUntilTheNextModeStarts() {
        show(endsAt = null, automation = ModeAutomation.Schedule, manual = LauncherModes.NO_MODE)

        compose.onNodeWithText("No mode").assertIsSelected()
        compose.onNodeWithText("Until the next mode starts").assertExists()
        compose.onNodeWithText("Follow schedule").assertIsNotSelected()
    }

    private fun show(
        endsAt: Long?,
        automation: ModeAutomation = ModeAutomation.None,
        manual: String = "detox",
    ) = compose.setContent {
        DastLauncherTheme {
            ModeSwitcherContent(
                state = ModeSwitcherState(
                    modes = listOf(ModeOption("detox", "Detox")),
                    automation = automation,
                    manualModeId = manual,
                    activeModeId = manual.takeIf { it == "detox" },
                    activeModeName = "Detox".takeIf { manual == "detox" },
                    activeActivation = ModeActivation.Manual,
                    activeEndsAt = endsAt,
                    open = true,
                ),
                onChoose = {},
            )
        }
    }
}
