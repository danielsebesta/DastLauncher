package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.model.ModeActivation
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
    fun aPinnedModeStaysUntilAutomatic() {
        show(endsAt = null)

        compose.onNodeWithText("Pinned until you choose Automatic", substring = true).assertExists()
    }

    private fun show(endsAt: Long?) = compose.setContent {
        DastLauncherTheme {
            ModeSwitcherContent(
                state = ModeSwitcherState(
                    modes = listOf(ModeOption("detox", "Detox")),
                    manualModeId = "detox",
                    activeModeId = "detox",
                    activeModeName = "Detox",
                    activeActivation = ModeActivation.Manual,
                    activeEndsAt = endsAt,
                    open = true,
                ),
                onChoose = {},
            )
        }
    }
}
