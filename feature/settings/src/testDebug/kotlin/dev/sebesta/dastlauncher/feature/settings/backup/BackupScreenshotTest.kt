package dev.sebesta.dastlauncher.feature.settings.backup

import android.view.View
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Density
import dev.sebesta.dastlauncher.core.designsystem.theme.ColorSource
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DefaultSeedColor
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.WallpaperHint
import dev.sebesta.dastlauncher.core.testing.ScreenshotVariant
import dev.sebesta.dastlauncher.core.testing.awaitFirstFrame
import dev.sebesta.dastlauncher.core.testing.captureRoboImageWhenSettled
import dev.sebesta.dastlauncher.core.testing.screenshotOptions
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The backup page in light, dark, 200 % font scale and right to left, in dark at 200 % font scale and in a seeded
 * colour scheme: the two rows at rest, the line an export leaves, and the confirmation, refusal and report a file
 * draws over them.
 *
 * Record with `./gradlew :feature:settings:recordRoborazziDebug`; any other test run compares against the goldens in
 * `src/test/screenshots`.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp-xhdpi")
internal class BackupScreenshotTest(
    private val screen: BackupScreenState,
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
                // Same theme as SettingsPreviewTheme, spelled out so the seed variant needs no src/main change.
                DastLauncherTheme(
                    darkTheme = variant.darkTheme,
                    colorSource = ColorSource.Seed(
                        variant.seedColorArgb?.let { Color(it.toInt()) } ?: DefaultSeedColor,
                    ),
                    wallpaper = WallpaperHint.NoColors,
                    reducedMotion = false,
                ) {
                    Box(modifier = Modifier.fillMaxSize().testTag(PAGE_TAG)) {
                        BackupScreen(state = screen.state, onEvent = {})
                    }
                }
            }
        }
        // A dialog draws in its own window, so it is captured as the dialog node; the rows as the page node.
        val node = if (screen.isDialog) composeRule.onNode(isDialog()) else composeRule.onNodeWithTag(PAGE_TAG)
        awaitFirstFrame(
            waitForIdle = composeRule::waitForIdle,
            capture = { node.captureToImage().asAndroidBitmap() },
            redraw = { composeRule.runOnUiThread { hostView?.rootView?.invalidate() } },
        )
        node.captureRoboImageWhenSettled(
            filePath = "src/test/screenshots/Backup${screen.name}_${variant.name}.png",
            roborazziOptions = screenshotOptions(),
            waitForIdle = composeRule::waitForIdle,
        )
    }

    internal enum class BackupScreenState(
        val state: BackupUiState,
        val isDialog: Boolean,
    ) {
        Idle(BackupPreviewData.idle, isDialog = false),
        Exported(BackupPreviewData.exported, isDialog = false),
        Confirm(BackupPreviewData.confirm, isDialog = true),
        Refused(BackupPreviewData.refused, isDialog = true),
        Done(BackupPreviewData.done, isDialog = true),
    }

    companion object {
        private const val PAGE_TAG = "backup_page"

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0} {1}")
        fun parameters(): List<Array<Any>> = BackupScreenState.entries.flatMap { screen ->
            listOf(
                ScreenshotVariant.Light,
                ScreenshotVariant.Dark,
                ScreenshotVariant.FontScale200,
                ScreenshotVariant.Rtl,
                ScreenshotVariant.DarkFontScale200,
                ScreenshotVariant.SeedColour,
            ).map { variant -> arrayOf(screen, variant) }
        }
    }
}
