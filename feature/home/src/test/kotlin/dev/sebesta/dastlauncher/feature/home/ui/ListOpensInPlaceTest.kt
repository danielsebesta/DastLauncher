package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.model.AppSection
import dev.sebesta.dastlauncher.feature.home.HomeScreen
import dev.sebesta.dastlauncher.feature.home.HomeUiState
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import dev.sebesta.dastlauncher.feature.home.data.toHomeSection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w393dp-h852dp-420dpi")
class ListOpensInPlaceTest {
    @get:Rule
    val compose = createComposeRule()

    private val letters = ('A'..'Z').map(Char::toString)

    @Test
    fun theFirstFrameOfTheListAlreadyShowsTheTouchedLetterInItsPlace() {
        compose.setContent {
            DastLauncherTheme {
                HomeScreen(
                    state = HomeUiState.Ready(
                        favouriteItems = PreviewData.favouriteItems,
                        sections = letters.map { letter ->
                            AppSection(letter, listOf(PreviewData.entry("$letter app", letter))).toHomeSection()
                        },
                    ),
                    onEvent = {},
                )
            }
        }
        compose.waitForIdle()
        val rail = compose.onNodeWithTag(HomeTestTags.RAIL).fetchSemanticsNode().boundsInRoot
        val pitch = rail.height / (letters.size + 3)
        val middle = Offset(rail.center.x, rail.top + pitch * (letters.indexOf("M") + 2))

        compose.mainClock.autoAdvance = false
        compose.onRoot().performTouchInput { down(middle) }
        val tops = mutableListOf<Float>()
        repeat(FRAMES) {
            compose.mainClock.advanceTimeByFrame()
            appTop("M app")?.let(tops::add)
                ?: assertTrue("the list is open without its letter", appTop("A app") == null)
        }

        assertTrue(tops.isNotEmpty())
        assertEquals(1, tops.distinct().size)
    }

    private fun appTop(label: String): Float? =
        compose.onAllNodes(
            hasText(label),
            useUnmergedTree = true,
        ).fetchSemanticsNodes().firstOrNull()?.boundsInRoot?.top

    private companion object {
        const val FRAMES = 6
    }
}
