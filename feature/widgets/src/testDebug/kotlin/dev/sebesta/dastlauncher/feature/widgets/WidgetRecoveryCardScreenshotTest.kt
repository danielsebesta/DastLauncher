package dev.sebesta.dastlauncher.feature.widgets

import android.view.View
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Density
import com.github.takahirom.roborazzi.captureRoboImage
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.testing.ScreenshotVariant
import dev.sebesta.dastlauncher.core.testing.awaitFirstFrame
import dev.sebesta.dastlauncher.core.testing.captureNodeImageWhenSettled
import dev.sebesta.dastlauncher.core.testing.screenshotOptions
import dev.sebesta.dastlauncher.data.widgets.WidgetRecovery
import dev.sebesta.dastlauncher.feature.widgets.ui.WidgetRecoveryCard
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h720dp-xhdpi")
internal class WidgetRecoveryCardScreenshotTest(
    private val recovery: WidgetRecovery,
    private val variant: ScreenshotVariant,
) {
    @get:Rule
    val composeRule = createComposeRule()

    private var hostView: View? = null

    @Test
    fun matchesGolden() {
        composeRule.setContent {
            val hostComposeView = LocalView.current
            SideEffect { hostView = hostComposeView }
            val density = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(density.density, fontScale = variant.fontScale),
                LocalLayoutDirection provides variant.layoutDirection,
            ) {
                DastLauncherTheme(darkTheme = variant.darkTheme) {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .background(Brush.linearGradient(WALLPAPER))
                            .padding(vertical = Spacing.Large)
                            .testTag(SCREEN_TAG),
                    ) {
                        WidgetRecoveryCard(
                            recovery = recovery,
                            label = "Weather",
                            onAction = {},
                            heightDp = SAVED_HEIGHT_DP,
                            modifier = Modifier.padding(horizontal = Spacing.Large),
                        )
                        Text(
                            text = "Favourites",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = Spacing.Large, vertical = Spacing.Small),
                        )
                    }
                }
            }
        }
        awaitFirstFrame(
            waitForIdle = composeRule::waitForIdle,
            capture = { composeRule.onNodeWithTag(SCREEN_TAG).captureToImage().asAndroidBitmap() },
            redraw = { composeRule.runOnUiThread { hostView?.rootView?.invalidate() } },
        )
        composeRule.onNodeWithTag(SCREEN_TAG)
            .captureNodeImageWhenSettled(waitForIdle = composeRule::waitForIdle)
            .captureRoboImage(
                filePath = "src/test/screenshots/WidgetRecovery${recovery.name}_${variant.name}.png",
                roborazziOptions = screenshotOptions(),
            )
    }

    private companion object {
        const val SCREEN_TAG = "screen"
        const val SAVED_HEIGHT_DP = 144
        val WALLPAPER = listOf(Color(0xFF2E5E4E), Color(0xFFE0B86A), Color(0xFF7A4B8C))

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0} {1}")
        fun parameters(): List<Array<Any>> = listOf(
            WidgetRecovery.SetUp,
            WidgetRecovery.AppNotInstalled,
            WidgetRecovery.CouldNotLoad,
        ).flatMap { recovery ->
            listOf(
                ScreenshotVariant.Light,
                ScreenshotVariant.Dark,
                ScreenshotVariant.FontScale200,
                ScreenshotVariant.Rtl,
            ).map { variant -> arrayOf(recovery, variant) }
        }
    }
}
