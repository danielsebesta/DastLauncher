package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.model.RailLook
import dev.sebesta.dastlauncher.feature.home.HomeScreen
import dev.sebesta.dastlauncher.feature.home.HomeUiState
import dev.sebesta.dastlauncher.feature.home.data.HomePreferences
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w393dp-h852dp-420dpi")
class HomeRailStaysPutTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun theRailKeepsItsPlaceWithFullSpacing() = assertStaysPut(RailLook(spacingPercent = RailLook.FULL_SPACING_PERCENT))

    @Test
    fun theRailKeepsItsPlaceWithSmallTightLetters() = assertStaysPut(RailLook(letterSp = 12, spacingPercent = 10))

    private fun assertStaysPut(look: RailLook) {
        compose.setContent {
            DastLauncherTheme {
                HomeScreen(
                    state = HomeUiState.Ready(
                        favouriteItems = PreviewData.favouriteItems,
                        sections = PreviewData.homeSections,
                        preferences = HomePreferences(railLook = look),
                    ),
                    onEvent = {},
                )
            }
        }
        val atRest = rail()

        compose.onRoot().performTouchInput { down(atRest.center) }
        assertEquals("on touch-down", atRest, rail())
        compose.onRoot().performTouchInput { moveTo(Offset(atRest.center.x, atRest.bottom + 40f)) }
        assertEquals("the touch strip, past the last letter", atRest, rail())
        compose.onRoot().performTouchInput { moveTo(Offset(atRest.left - 200f, atRest.center.y)) }
        assertEquals("while scrubbing", atRest, rail())
        compose.onRoot().performTouchInput { up() }
        assertEquals("in the open list", atRest, rail())

        compose.onNodeWithTag(HomeTestTags.RAIL).performSemanticsAction(SemanticsActions.SetProgress) { it(0f) }
        assertEquals("back on Home", atRest, rail())
    }

    private fun rail(): Rect {
        compose.waitForIdle()
        return compose.onNodeWithTag(HomeTestTags.RAIL).fetchSemanticsNode().boundsInRoot
    }
}
