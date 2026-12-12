package dev.sebesta.dastlauncher.feature.mediacard

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.feature.mediacard.preview.MediaCardPreviewData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h720dp-xxhdpi")
class MediaCardTest {
    @get:Rule
    val compose = createComposeRule()

    private val events = mutableListOf<MediaCardEvent>()
    private val context: Context = ApplicationProvider.getApplicationContext()

    private fun string(id: Int, vararg args: Any) = context.getString(id, *args)

    private fun show(state: MediaCardState = MediaCardPreviewData.playing) {
        events.clear()
        compose.setContent {
            DastLauncherTheme { MediaCard(state = state, onEvent = { events += it }) }
        }
    }

    private fun sampleArtwork() = Bitmap.createBitmap(
        ARTWORK_SIZE_PX,
        ARTWORK_SIZE_PX,
        Bitmap.Config.ARGB_8888,
    ).also { bitmap ->
        val canvas = Canvas(bitmap)
        canvas.drawColor(android.graphics.Color.rgb(ARTWORK_RED, ARTWORK_GREEN, ARTWORK_BLUE))
        canvas.drawCircle(
            ARTWORK_SIZE_PX / 2f,
            ARTWORK_SIZE_PX / 2f,
            ARTWORK_SIZE_PX / 4f,
            Paint(Paint.ANTI_ALIAS_FLAG),
        )
    }.asImageBitmap()

    @Test
    fun titleAndArtistAreVisible() {
        show()
        compose.onNodeWithText("Midnight City").assertIsDisplayed()
        compose.onNodeWithText("M83").assertIsDisplayed()
    }

    @Test
    fun playPauseFiresEvent() {
        show()
        compose.onNodeWithContentDescription(string(R.string.media_card_pause)).performClick()
        assertEquals(listOf(MediaCardEvent.PlayPause), events)
    }

    @Test
    fun sessionSwitcherFiresStepSession() {
        show()
        compose
            .onNodeWithContentDescription(string(R.string.media_card_switch_session, "1/2"))
            .performClick()
        assertEquals(listOf(MediaCardEvent.StepSession), events)
    }

    @Test
    fun clickingTitleOpensSession() {
        show(MediaCardPreviewData.playing.copy(sessionSwitcherLabel = null))
        compose.onNodeWithText("Midnight City").performClick()
        assertEquals(listOf(MediaCardEvent.OpenSession), events)
    }

    @Test
    fun clickingArtworkOpensSession() {
        show(
            MediaCardPreviewData.playing.copy(
                sessionSwitcherLabel = null,
                albumArt = sampleArtwork(),
            ),
        )
        val row = compose
            .onNodeWithContentDescription(string(R.string.media_card_open_session, "Music"))
            .fetchSemanticsNode()
            .boundsInRoot
        val density = context.resources.displayMetrics.density
        val artworkCenterX = row.left + Sizes.MediaArtwork.value * density / 2f
        compose.onRoot().performTouchInput { click(Offset(artworkCenterX, row.center.y)) }
        assertEquals(listOf(MediaCardEvent.OpenSession), events)
    }

    @Test
    fun noArtworkHasNoUnnamedClickableNode() {
        show(
            MediaCardPreviewData.playing.copy(
                sessionSwitcherLabel = null,
                albumArt = null,
                showAlbumArt = true,
            ),
        )
        compose.onAllNodesWithContentDescription("").assertCountEquals(0)
        val unnamed =
            compose
                .onAllNodes(hasClickAction())
                .fetchSemanticsNodes()
                .filter { it.isUnnamedClickable() }
        assertTrue("Unnamed clickable nodes: $unnamed", unnamed.isEmpty())
        // The empty artwork slot is space only: tapping where it sits reaches the one Row target.
        val row = compose
            .onNodeWithContentDescription(string(R.string.media_card_open_session, "Music"))
            .fetchSemanticsNode()
            .boundsInRoot
        val density = context.resources.displayMetrics.density
        val artworkCenterX = row.left + Sizes.MediaArtwork.value * density / 2f
        compose.onRoot().performTouchInput { click(Offset(artworkCenterX, row.center.y)) }
        assertEquals(listOf(MediaCardEvent.OpenSession), events)
    }

    @Test
    fun progressBarExposesPositionDurationAndRange() {
        show()
        val node =
            compose
                .onNodeWithContentDescription(string(R.string.media_card_progress))
        node.assertIsDisplayed()
        val config = node.fetchSemanticsNode().config
        assertEquals(
            string(R.string.media_card_progress_position, "1:35", "4:00"),
            config.getOrNull(SemanticsProperties.StateDescription),
        )
        assertEquals(
            androidx.compose.ui.semantics.ProgressBarRangeInfo(
                MediaCardPreviewData.playing.progress!!.fraction,
                0f..1f,
            ),
            config.getOrNull(SemanticsProperties.ProgressBarRangeInfo),
        )
    }

    @Test
    fun formatMediaTimeFormatsMinutesAndHours() {
        assertEquals("0:00", formatMediaTime(0L))
        assertEquals("1:35", formatMediaTime(95_000L))
        assertEquals("4:00", formatMediaTime(240_000L))
        assertEquals("1:01:01", formatMediaTime(3_661_000L))
    }

    @Test
    fun pausedShowsPlayAndFiresPlayPause() {
        val paused =
            MediaCardPreviewData.playing.copy(
                transport = MediaCardPreviewData.playing.transport.copy(isPlaying = false),
            )
        show(paused)
        compose.onNodeWithContentDescription(string(R.string.media_card_pause)).assertDoesNotExist()
        compose.onNodeWithContentDescription(string(R.string.media_card_play)).performClick()
        assertEquals(listOf(MediaCardEvent.PlayPause), events)
    }

    @Test
    fun hiddenTransportControlsAreAbsent() {
        val hidden =
            MediaCardPreviewData.playing.copy(
                transport =
                MediaCardPreviewData.playing.transport.copy(
                    showPrevious = false,
                    showNext = false,
                    showStop = false,
                ),
            )
        show(hidden)
        compose.onNodeWithContentDescription(string(R.string.media_card_previous)).assertDoesNotExist()
        compose.onNodeWithContentDescription(string(R.string.media_card_next)).assertDoesNotExist()
        compose.onNodeWithContentDescription(string(R.string.media_card_stop)).assertDoesNotExist()
        compose.onNodeWithContentDescription(string(R.string.media_card_pause)).assertIsDisplayed()
    }

    private fun SemanticsNode.isUnnamedClickable(): Boolean {
        if (!config.contains(SemanticsActions.OnClick)) return false
        val onClickLabel = config.getOrNull(SemanticsActions.OnClick)?.label.orEmpty()
        val description = config.getOrNull(SemanticsProperties.ContentDescription).orEmpty().joinToString("")
        val text = config.getOrNull(SemanticsProperties.Text).orEmpty().joinToString("") { it.text }
        return onClickLabel.isBlank() && description.isBlank() && text.isBlank()
    }

    private companion object {
        const val ARTWORK_SIZE_PX = 120
        const val ARTWORK_RED = 0x3A
        const val ARTWORK_GREEN = 0x4A
        const val ARTWORK_BLUE = 0x6B
    }
}
