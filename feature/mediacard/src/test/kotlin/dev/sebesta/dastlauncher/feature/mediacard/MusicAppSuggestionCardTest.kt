package dev.sebesta.dastlauncher.feature.mediacard

import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.data.media.MusicAppSuggestion
import dev.sebesta.dastlauncher.feature.mediacard.preview.MusicAppSuggestionPreviewData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h720dp-xxhdpi")
class MusicAppSuggestionCardTest {
    @get:Rule
    val compose = createComposeRule()

    private val events = mutableListOf<MusicAppSuggestionEvent>()
    private val context: Context = ApplicationProvider.getApplicationContext()

    private fun string(id: Int, vararg args: Any) = context.getString(id, *args)

    private fun show(suggestion: MusicAppSuggestion?) {
        events.clear()
        compose.setContent {
            DastLauncherTheme {
                Box(modifier = Modifier.fillMaxSize().padding(Spacing.Large)) {
                    MusicAppSuggestionCard(suggestion = suggestion, onEvent = { events += it })
                }
            }
        }
    }

    @Test
    fun wiredSuggestionShowsTitleAndBothActions() {
        show(MusicAppSuggestionPreviewData.wired)

        compose.onNodeWithText(string(R.string.music_suggestion_title_wired)).assertIsDisplayed()
        compose.onNodeWithText(string(R.string.music_suggestion_open, "Music")).assertIsDisplayed()
        compose.onNodeWithContentDescription(string(R.string.music_suggestion_dismiss_icon)).assertIsDisplayed()
    }

    @Test
    fun bluetoothSuggestionUsesTheBluetoothTitle() {
        show(MusicAppSuggestionPreviewData.bluetooth)

        compose.onNodeWithText(string(R.string.music_suggestion_title_bluetooth)).assertIsDisplayed()
    }

    @Test
    fun openReportsTheSuggestedPackage() {
        show(MusicAppSuggestionPreviewData.wired)

        compose.onNodeWithText(string(R.string.music_suggestion_open, "Music")).performClick()

        assertEquals(listOf(MusicAppSuggestionEvent.Open("com.example.music")), events)
    }

    @Test
    fun theCrossDismisses() {
        show(MusicAppSuggestionPreviewData.wired)

        compose.onNodeWithContentDescription(string(R.string.music_suggestion_dismiss_icon)).performClick()

        assertEquals(listOf<MusicAppSuggestionEvent>(MusicAppSuggestionEvent.Dismiss), events)
    }

    @Test
    fun nullSuggestionRendersNothing() {
        show(null)

        compose.onNodeWithText(string(R.string.music_suggestion_title_wired)).assertDoesNotExist()
        compose.onNodeWithText(string(R.string.music_suggestion_open, "Music")).assertDoesNotExist()
        assertTrue(events.isEmpty())
    }

    @Test
    fun actionTargetsAreAtLeast48Dp() {
        show(MusicAppSuggestionPreviewData.wired)

        val open = compose.onNodeWithText(string(R.string.music_suggestion_open, "Music"))
            .assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        val close = compose.onNodeWithContentDescription(string(R.string.music_suggestion_dismiss_icon))
            .assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        val min = 48f * context.resources.displayMetrics.density
        assertTrue(open.height >= min)
        assertTrue(close.width >= min && close.height >= min)
    }

    @Test
    fun theCardOpensAndClosesInsteadOfJumping() {
        var suggestion by mutableStateOf<MusicAppSuggestion?>(null)
        compose.setContent {
            DastLauncherTheme(reducedMotion = false) {
                Column {
                    MusicAppSuggestionCard(suggestion = suggestion, onEvent = {})
                    Text("Below")
                }
            }
        }
        compose.waitForIdle()
        assertEquals(0f, topOfTheRest(), 0f)

        val opening = framesAfter { suggestion = MusicAppSuggestionPreviewData.wired }
        val open = topOfTheRest()
        assertTrue(opening.toString(), opening.any { it > 0f && it < open })

        val closing = framesAfter { suggestion = null }
        assertTrue(closing.toString(), closing.any { it > 0f && it < open })
        assertEquals(0f, topOfTheRest(), 0f)
    }

    private fun framesAfter(change: () -> Unit): List<Float> {
        compose.mainClock.autoAdvance = false
        change()
        Snapshot.sendApplyNotifications()
        val tops = List(6) {
            compose.mainClock.advanceTimeByFrame()
            topOfTheRest()
        }
        compose.mainClock.autoAdvance = true
        compose.waitForIdle()
        return tops
    }

    private fun topOfTheRest(): Float = compose.onNodeWithText("Below").fetchSemanticsNode().boundsInRoot.top
}
