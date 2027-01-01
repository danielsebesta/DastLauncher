package dev.sebesta.dastlauncher.core.designsystem.illustration

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp-xhdpi")
class IllustrationImageTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun compactPicturesKeepTheirLandscapeProportions() {
        composeRule.setContent {
            DastLauncherTheme(reducedMotion = true) {
                Box(Modifier.fillMaxSize()) {
                    IllustrationImage(Illustration.NoNotifications, Modifier.testTag(PICTURE))
                }
            }
        }
        composeRule.onNodeWithTag(PICTURE).assertWidthIsEqualTo(112.dp).assertHeightIsEqualTo(77.dp)
    }

    private companion object {
        const val PICTURE = "picture"
    }
}
