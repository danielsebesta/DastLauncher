package dev.sebesta.dastlauncher.feature.mediacard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.feature.mediacard.preview.MediaCardPreviewData
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h720dp-mdpi")
class MediaCardContainerTest {
    @get:Rule
    val compose = createComposeRule()

    private var wallpaper by mutableStateOf(Color.White)
    private var container = Color.Unspecified

    @Test
    fun theWallpaperDoesNotShowThroughTheCard() {
        compose.setContent {
            DastLauncherTheme {
                container = MaterialTheme.colorScheme.secondaryContainer
                Box(Modifier.fillMaxWidth().background(wallpaper).testTag(CARD)) {
                    MediaCard(state = MediaCardPreviewData.playing, onEvent = {})
                }
            }
        }
        compose.waitForIdle()
        val overWhite = fillBetweenTheControls()

        wallpaper = Color.Black
        compose.waitForIdle()

        assertEquals(container, overWhite)
        assertEquals(container, fillBetweenTheControls())
    }

    private fun fillBetweenTheControls(): Color {
        val pixels = compose.onNodeWithTag(CARD).captureToImage().toPixelMap()
        return pixels[pixels.width / 2, pixels.height / 2 - FROM_CENTER_TO_TOP_PADDING]
    }

    private companion object {
        const val CARD = "card"
        const val FROM_CENTER_TO_TOP_PADDING = 30
    }
}
