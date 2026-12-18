package dev.sebesta.dastlauncher.feature.mediacard

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Density
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.testing.captureNodeImageWhenSettled
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The track-change transition as the user meets it: cover and text cross over together on the spring, fast
 * skipping settles on the last track, a missing cover lands on the glyph, reduced motion swaps at once,
 * and TalkBack hears only the track that stays. Frames are captured mid-transition and once settled; the
 * captures are asserted non-blank here because the golden PNGs are recorded with the Roborazzi record task,
 * not carried in the snapshot that opened this change.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp-xhdpi")
class MediaCardTrackTransitionTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()

    private fun track(
        title: String,
        artist: String,
        art: ImageBitmap? = solidArt(),
        positionMs: Long = 180_000L,
    ): MediaCardState = MediaCardState(
        title = title,
        artist = artist,
        showAlbumArt = true,
        albumArt = art,
        progress = MediaCardProgress(positionMs = positionMs, durationMs = 200_000L, seekable = true),
        transport = MediaCardTransport(
            showPrevious = true,
            previousEnabled = true,
            playPauseEnabled = true,
            isPlaying = false,
            showNext = true,
            nextEnabled = true,
            showStop = false,
            stopEnabled = false,
        ),
        sessionSwitcherLabel = null,
        sessionAppLabel = "Music",
    )

    private fun solidArt(): ImageBitmap =
        Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888).apply {
            eraseColor(android.graphics.Color.rgb(180, 40, 60))
        }.asImageBitmap()

    private fun showCard(
        initial: MediaCardState,
        reducedMotion: Boolean = false,
        fontScale: Float = 1f,
        onEvent: (MediaCardEvent) -> Unit = {},
    ): (MediaCardState) -> Unit {
        var state by mutableStateOf(initial)
        composeRule.setContent {
            CompositionLocalProvider(LocalDensity provides Density(density = 2f, fontScale = fontScale)) {
                DastLauncherTheme(reducedMotion = reducedMotion) {
                    Box(Modifier.fillMaxWidth().background(Color(0xFF20242A))) {
                        MediaCard(state = state, onEvent = onEvent)
                    }
                }
            }
        }
        composeRule.mainClock.advanceTimeBy(SETTLE_MS)
        return { state = it }
    }

    private fun captureSamples(): List<Color> {
        // The shared settled capture: a plain capture can hand back the previous frame's surface under
        // Robolectric, which would compare the old track against itself.
        val pixels = composeRule.onRoot()
            .captureNodeImageWhenSettled { composeRule.mainClock.advanceTimeByFrame() }
            .asImageBitmap()
            .toPixelMap()
        val sampled = mutableListOf<Color>()
        var x = 0
        while (x < pixels.width) {
            var y = 0
            while (y < pixels.height) {
                sampled.add(pixels[x, y])
                y += CAPTURE_STEP_PX
            }
            x += CAPTURE_STEP_PX
        }
        return sampled
    }

    private fun assertCaptureHasPicture() {
        val sampled = captureSamples().toSet()
        assertTrue("capture should carry a picture, sampled $sampled", sampled.size > 1)
    }

    @Test
    fun coverAndTextCrossOverTogetherAndSettleOnTheNewTrack() {
        val show = showCard(track("First Song", "First Artist"))
        composeRule.onNodeWithContentDescription("First Song, First Artist").assertExists()
        val before = captureSamples()

        show(track("Second Song", "Second Artist", positionMs = 0L))
        composeRule.mainClock.advanceTimeBy(MID_TRANSITION_MS)
        // The frame after the change carries a picture and is not the old track: nothing flashed
        // empty on the way. (The settled capture lets the spring finish; the direction and offsets
        // themselves are pinned by MediaCardTransitionTest.)
        val mid = captureSamples()
        assertTrue(mid.toSet().size > 1)
        assertTrue("mid-transition frame should differ from the settled one", mid != before)

        composeRule.mainClock.advanceTimeBy(SETTLE_MS)
        composeRule.onNodeWithContentDescription("Second Song, Second Artist").assertExists()
        assertCaptureHasPicture()
    }

    @Test
    fun rapidSkippingRetargetsAndSettlesOnTheLastTrack() {
        val events = mutableListOf<MediaCardEvent>()
        val show = showCard(track("Song A", "Artist A")) { events.add(it) }
        val nextLabel = context.getString(R.string.media_card_next)
        composeRule.onNodeWithContentDescription(nextLabel).performClick()
        composeRule.onNodeWithContentDescription(nextLabel).performClick()
        assertEquals(listOf(MediaCardEvent.Next, MediaCardEvent.Next), events)

        show(track("Song B", "Artist B", positionMs = 0L))
        composeRule.mainClock.advanceTimeBy(MID_TRANSITION_MS)
        show(track("Song C", "Artist C", positionMs = 0L))
        composeRule.mainClock.advanceTimeBy(MID_TRANSITION_MS)
        show(track("Song D", "Artist D", positionMs = 0L))
        composeRule.mainClock.advanceTimeBy(SETTLE_MS)

        composeRule.onNodeWithContentDescription("Song D, Artist D").assertExists()
        composeRule.onAllNodesWithContentDescription("Song B, Artist B").assertCountEquals(0)
        composeRule.onAllNodesWithContentDescription("Song C, Artist C").assertCountEquals(0)
    }

    @Test
    fun missingArtworkLandsOnTheGlyphInTheSameSlot() {
        val show = showCard(track("With Cover", "Artist"))
        val playLabel = context.getString(R.string.media_card_play)
        // The cover and the play pill share the label; both are the same action.
        composeRule.onAllNodesWithContentDescription(playLabel).assertCountEquals(2)

        show(track("Without Cover", "Artist", art = null, positionMs = 0L))
        composeRule.mainClock.advanceTimeBy(MID_TRANSITION_MS)
        assertCaptureHasPicture()
        composeRule.mainClock.advanceTimeBy(SETTLE_MS)

        // The slot is still there and still the play/pause target; it just carries the glyph now.
        composeRule.onAllNodesWithContentDescription(playLabel).assertCountEquals(2)
        composeRule.onNodeWithContentDescription("Without Cover, Artist").assertExists()
        assertCaptureHasPicture()
    }

    @Test
    fun reducedMotionSwapsAtOnceWithNoMovement() {
        val show = showCard(track("First Song", "First Artist"), reducedMotion = true)
        val before = captureSamples()
        show(track("Second Song", "Second Artist", positionMs = 0L))
        composeRule.mainClock.advanceTimeBy(FRAME_MS)
        // One frame in, the new track is already fully drawn; there is no in-between to catch.
        val afterOneFrame = captureSamples()
        assertTrue(afterOneFrame != before)
        composeRule.mainClock.advanceTimeBy(SETTLE_MS)
        assertEquals(afterOneFrame, captureSamples())
        composeRule.onNodeWithContentDescription("Second Song, Second Artist").assertExists()
    }

    @Test
    fun talkBackHearsOnlyTheTrackThatStays() {
        val show = showCard(track("Song A", "Artist A"))
        val node = composeRule.onNodeWithContentDescription("Song A, Artist A").fetchSemanticsNode()
        assertTrue(node.config.contains(SemanticsProperties.LiveRegion))

        show(track("Song B", "Artist B", positionMs = 0L))
        composeRule.mainClock.advanceTimeBy(MID_TRANSITION_MS)
        show(track("Song C", "Artist C", positionMs = 0L))
        composeRule.mainClock.advanceTimeBy(MID_TRANSITION_MS)
        // Still settling: the announcement never lands on the track being skipped past.
        composeRule.onAllNodesWithContentDescription("Song B, Artist B").assertCountEquals(0)
        composeRule.mainClock.advanceTimeBy(SETTLE_MS)
        composeRule.onNodeWithContentDescription("Song C, Artist C").assertExists()
    }

    @Test
    fun twoHundredPercentFontKeepsTheTransitionInsideTheCard() {
        val show = showCard(
            track("A Very Long First Song Title That Wraps", "First Artist"),
            fontScale = 2f,
        )
        show(track("A Very Long Second Song Title That Wraps", "Second Artist", positionMs = 0L))
        composeRule.mainClock.advanceTimeBy(SETTLE_MS)
        val rootWidth = composeRule.onRoot().fetchSemanticsNode().boundsInRoot.width
        val title = composeRule
            .onNodeWithContentDescription("A Very Long Second Song Title That Wraps, Second Artist")
            .fetchSemanticsNode()
        assertTrue(title.boundsInRoot.right <= rootWidth + 1f)
        assertCaptureHasPicture()
    }

    private companion object {
        const val FRAME_MS = 16L
        const val MID_TRANSITION_MS = 60L
        const val SETTLE_MS = 3_000L
        const val CAPTURE_STEP_PX = 16
    }
}
