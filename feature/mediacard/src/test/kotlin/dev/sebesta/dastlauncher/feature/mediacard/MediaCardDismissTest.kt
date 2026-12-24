package dev.sebesta.dastlauncher.feature.mediacard

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeRight
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.feature.mediacard.preview.MediaCardPreviewData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h720dp-mdpi")
class MediaCardDismissTest {
    @get:Rule
    val compose = createComposeRule()

    private var state by mutableStateOf(MediaCardPreviewData.playing)
    private var onDismiss: () -> Unit = {}
    private var dismissals = 0

    @Test
    fun aDismissedCardLeavesNoRoomBehind() {
        onDismiss = { state = state.copy(motion = MediaCardMotion.Collapsing) }

        swipeAway()
        compose.waitForIdle()

        assertEquals(1, dismissals)
        assertEquals(0, roomTaken())
    }

    @Test
    fun aHiddenCardTakesNoRoomWhileItsPlayerKeepsReporting() {
        onDismiss = { state = state.copy(motion = MediaCardMotion.Collapsing) }
        swipeAway()
        compose.waitForIdle()

        state = state.copy(transport = state.transport.copy(isPlaying = false))
        compose.waitForIdle()
        state = state.copy(title = "Midnight City (live)")
        compose.waitForIdle()

        assertEquals(1, dismissals)
        assertEquals(0, roomTaken())
    }

    @Test
    fun aCardThatComesBackWhileItClosesIsSeenAgain() {
        onDismiss = {
            state = state.copy(motion = MediaCardMotion.Collapsing)
        }
        compose.mainClock.autoAdvance = false
        swipeAway()
        while (dismissals == 0) compose.mainClock.advanceTimeByFrame()
        repeat(3) { compose.mainClock.advanceTimeByFrame() }

        state = state.copy(motion = MediaCardMotion.Appearing)
        compose.mainClock.autoAdvance = true

        assertCardIsInItsPlace()
    }

    @Test
    fun aCardThatIsNotHiddenReturnsToItsPlace() {
        swipeAway()

        compose.mainClock.advanceTimeBy(2_000)

        assertEquals(1, dismissals)
        assertCardIsInItsPlace()
    }

    private fun swipeAway() {
        compose.setContent {
            DastLauncherTheme {
                Box(Modifier.testTag(ROOM)) {
                    MediaCard(
                        state = state,
                        onEvent = { event ->
                            if (event == MediaCardEvent.Dismiss) {
                                dismissals++
                                onDismiss()
                            }
                        },
                    )
                }
            }
        }
        compose.mainClock.advanceTimeByFrame()
        compose.onNodeWithTag(ROOM).performTouchInput { swipeRight() }
    }

    private fun roomTaken(): Int = compose.onNodeWithTag(ROOM).fetchSemanticsNode().size.height

    private fun assertCardIsInItsPlace() {
        compose.waitForIdle()
        val label = trackAnnouncementLabel("Midnight City", "M83", "Music")
        val track = compose.onNodeWithContentDescription(label).fetchSemanticsNode().boundsInRoot
        val window = compose.onRoot().fetchSemanticsNode().boundsInRoot
        assertTrue("the card takes room", roomTaken() > 0)
        assertTrue("the track is on screen: $track", track.left < window.right && track.width > 0f)
        assertTrue("the track starts at the card: $track", track.left < window.width / 2)
    }

    private companion object {
        const val ROOM = "room"
    }
}
