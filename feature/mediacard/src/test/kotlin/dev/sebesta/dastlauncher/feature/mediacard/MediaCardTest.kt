package dev.sebesta.dastlauncher.feature.mediacard

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.feature.mediacard.preview.MediaCardPreviewData
import org.junit.Assert.assertEquals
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
}
