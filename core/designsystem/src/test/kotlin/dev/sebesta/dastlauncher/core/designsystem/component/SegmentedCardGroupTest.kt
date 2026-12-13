package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.WallpaperCardSurface
import dev.sebesta.dastlauncher.core.testing.assertMinTouchTargetHeight
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp-xhdpi")
class SegmentedCardGroupTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun rendersConditionalAndListRowsWithMinimumTouchTargets() {
        var clicks by mutableIntStateOf(0)
        composeRule.setContent {
            DastLauncherTheme {
                SegmentedCardGroup {
                    item { SettingsNavigationRow(title = "First", onClick = { clicks++ }) }
                    items(listOf("Second", "Third")) { title ->
                        SettingsValueRow(title = title, value = "Value", onClick = {})
                    }
                }
            }
        }

        composeRule.onNodeWithText("First")
            .assertMinTouchTargetHeight(Sizes.MinTouchTarget)
            .performClick()
        assertEquals(1, clicks)
        composeRule.onNodeWithText("Second").assertMinTouchTargetHeight(Sizes.MinTouchTarget)
        composeRule.onNodeWithText("Third").assertMinTouchTargetHeight(Sizes.MinTouchTarget)
    }

    @Test
    fun wallpaperCardSurfaceMapsOnWallpaperRolesToSurfaceRoles() {
        var observedOnWallpaper = Color.Unspecified
        var expectedOnSurface = Color.Unspecified
        var observedScrim = Color.Unspecified

        composeRule.setContent {
            DastLauncherTheme(darkTheme = false) {
                WallpaperCardSurface {
                    expectedOnSurface = MaterialTheme.colorScheme.onSurface
                    observedOnWallpaper = DastTheme.onWallpaperColors.onWallpaper
                    observedScrim = DastTheme.onWallpaperColors.scrim
                    Text(text = "Card")
                }
            }
        }

        assertEquals(expectedOnSurface, observedOnWallpaper)
        assertEquals(Color.Transparent, observedScrim)
    }
}
