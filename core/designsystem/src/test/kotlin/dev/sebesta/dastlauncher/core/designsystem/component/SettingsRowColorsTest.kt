package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.material3.ListItemColors
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.v2.createComposeRule
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SettingsRowColorsTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun `a row keeps the surface of its group while it is disabled`() {
        lateinit var rows: Map<String, ListItemColors>

        compose.setContent {
            DastLauncherTheme {
                rows = mapOf("calm" to calmListItemColors(), "destructive" to destructiveListItemColors())
            }
        }
        compose.waitForIdle()

        rows.forEach { (kind, colors) ->
            assertEquals(kind, Color.Transparent, colors.containerColor)
            assertEquals(kind, Color.Transparent, colors.disabledContainerColor)
        }
    }
}
