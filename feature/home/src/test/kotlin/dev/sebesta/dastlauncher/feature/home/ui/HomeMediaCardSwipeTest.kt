package dev.sebesta.dastlauncher.feature.home.ui

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.data.media.MediaCardContent
import dev.sebesta.dastlauncher.data.media.MediaTrackIdentity
import dev.sebesta.dastlauncher.data.media.MediaTransportButtons
import dev.sebesta.dastlauncher.feature.home.HomeEvent
import dev.sebesta.dastlauncher.feature.home.HomeMediaCard
import dev.sebesta.dastlauncher.feature.home.HomeScreen
import dev.sebesta.dastlauncher.feature.home.HomeUiState
import dev.sebesta.dastlauncher.feature.home.data.HomePreferences
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import dev.sebesta.dastlauncher.feature.mediacard.MediaCardEvent
import dev.sebesta.dastlauncher.feature.mediacard.MediaCardMotion
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import dev.sebesta.dastlauncher.feature.mediacard.R as MediaCardR

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h720dp-xxhdpi")
class HomeMediaCardSwipeTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val events = mutableListOf<HomeEvent>()
    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun aSidewaysSwipeOnTheMediaCardHidesIt() {
        val state = HomeUiState.Ready(
            favouriteItems = PreviewData.favouriteItems,
            sections = PreviewData.homeSections,
            preferences = HomePreferences(),
            mediaCard = testMediaCard(),
        )
        compose.setContent { DastLauncherTheme { HomeScreen(state, onEvent = { events += it }, header = {}) } }
        compose.waitForIdle()

        compose.onNodeWithContentDescription(
            context.getString(MediaCardR.string.media_card_pause),
        ).performTouchInput { swipeLeft(startX = centerX, endX = centerX - Sizes.HomeRowMinHeight.toPx() * 3) }
        compose.waitForIdle()

        assertTrue(events.toString(), events.contains(HomeEvent.MediaCardAction(MediaCardEvent.Dismiss)))
    }
}

internal fun testMediaCard(title: String = "Song") = HomeMediaCard(
    content = MediaCardContent(
        packageName = "music.app",
        appLabel = "Music",
        title = title,
        artist = "Artist",
        track = MediaTrackIdentity("1", title, "Artist"),
        artwork = null,
        positionMs = 0,
        durationMs = 1_000,
        transport = MediaTransportButtons(
            previousEnabled = true,
            playPauseEnabled = true,
            isPlaying = true,
            nextEnabled = true,
            stopIncluded = false,
            stopEnabled = false,
        ),
    ),
    motion = MediaCardMotion.Stable,
)
