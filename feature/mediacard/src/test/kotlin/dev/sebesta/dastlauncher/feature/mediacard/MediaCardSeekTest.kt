package dev.sebesta.dastlauncher.feature.mediacard

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeRight
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.feature.mediacard.preview.MediaCardPreviewData
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h720dp-mdpi")
class MediaCardSeekTest {
    @get:Rule
    val compose = createComposeRule()

    private val events = mutableListOf<MediaCardEvent>()

    private fun show(seekable: Boolean) {
        val playing = MediaCardPreviewData.playing
        val state = playing.copy(progress = playing.progress?.copy(seekable = seekable))
        compose.setContent { DastLauncherTheme { MediaCard(state = state, onEvent = events::add) } }
    }

    private fun bar() = compose.onNodeWithContentDescription("Playback progress", useUnmergedTree = true)

    @Test
    fun tappingTheBottomOfPauseDoesNotSeek() {
        show(seekable = true)

        compose.onNodeWithContentDescription("Pause").performTouchInput {
            click(Offset(center.x, height - 1f))
        }

        assertEquals(listOf<MediaCardEvent>(MediaCardEvent.PlayPause), events)
    }

    @Test
    fun aTapOnTheBarSeeksToThatPlace() {
        show(seekable = true)

        bar().performTouchInput {
            down(Offset(width / 2f, height / 2f))
            up()
        }

        assertEquals(listOf<MediaCardEvent>(MediaCardEvent.SeekTo(120_000)), events)
    }

    @Test
    fun aDragAlongTheBarSeeksWhereItEndsAndKeepsTheCard() {
        show(seekable = true)

        bar().performTouchInput {
            swipeRight(startX = width * 0.25f, endX = width * 0.75f)
        }
        compose.waitForIdle()

        assertEquals(listOf<MediaCardEvent>(MediaCardEvent.SeekTo(180_000)), events)
    }
}
