package dev.sebesta.dastlauncher.feature.home.ui

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.feature.home.HomeScreen
import dev.sebesta.dastlauncher.feature.home.HomeUiState
import dev.sebesta.dastlauncher.feature.home.data.HomePreferences
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import dev.sebesta.dastlauncher.feature.mediacard.MediaCardMotion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h720dp-xxhdpi")
class HomeCardOpeningTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private var state by mutableStateOf(
        HomeUiState.Ready(
            favouriteItems = PreviewData.favouriteItems,
            sections = PreviewData.homeSections,
            preferences = HomePreferences(),
        ),
    )

    @Test
    fun theFirstMediaCardPushesTheFavoritesDownSmoothly() {
        show()
        val before = firstFavoriteTop()

        val path = framesAfter {
            state = state.copy(mediaCard = testMediaCard().copy(motion = MediaCardMotion.Appearing))
        }
        val after = firstFavoriteTop()

        assertTrue("$before to $after", after > before)
        assertTrue(path.toString(), path.any { it > before + 1f && it < after - 1f })
    }

    @Test
    fun theDismissedHintMakesRoomSmoothly() {
        state = state.copy(showNotHomeCard = true)
        show()
        val before = firstFavoriteTop()

        val path = framesAfter { state = state.copy(showNotHomeCard = false) }
        val after = firstFavoriteTop()

        assertTrue("$before to $after", after < before)
        assertTrue(path.toString(), path.any { it < before - 1f && it > after + 1f })
        assertEquals(after, path.min().coerceAtMost(after), 1f)
    }

    private fun show() {
        compose.setContent { DastLauncherTheme(reducedMotion = false) { HomeScreen(state, onEvent = {}) } }
        compose.waitForIdle()
    }

    private fun framesAfter(change: () -> Unit): List<Float> {
        compose.mainClock.autoAdvance = false
        change()
        Snapshot.sendApplyNotifications()
        val path = List(8) {
            compose.mainClock.advanceTimeByFrame()
            firstFavoriteTop()
        }
        compose.mainClock.autoAdvance = true
        compose.waitForIdle()
        return path
    }

    private fun firstFavoriteTop() = compose.onNodeWithText("Phone").fetchSemanticsNode().boundsInRoot.top
}
