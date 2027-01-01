package dev.sebesta.dastlauncher.feature.home

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class HomeModeSurfaceTest {
    @get:Rule
    val compose = createComposeRule()

    private var color by mutableStateOf<Color?>(null)
    private var ran = 0

    @Test
    fun `a served home press does not run again when a mode changes the background`() {
        compose.setContent {
            DastLauncherTheme { HomeModeSurface(color) { OncePerRequest(requests = 1) { ran++ } } }
        }
        compose.waitForIdle()
        assertEquals(1, ran)

        color = Color.Black
        compose.waitForIdle()
        color = null
        compose.waitForIdle()

        assertEquals(1, ran)
    }
}
