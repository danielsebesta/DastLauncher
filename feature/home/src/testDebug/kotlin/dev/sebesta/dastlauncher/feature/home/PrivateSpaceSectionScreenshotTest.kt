package dev.sebesta.dastlauncher.feature.home

import android.view.View
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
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
import dev.sebesta.dastlauncher.core.designsystem.theme.ColorSource
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DefaultSeedColor
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.WallpaperHint
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.core.testing.ScreenshotVariant
import dev.sebesta.dastlauncher.core.testing.awaitFirstFrame
import dev.sebesta.dastlauncher.core.testing.captureRoboImageWhenSettled
import dev.sebesta.dastlauncher.core.testing.screenshotOptions
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import dev.sebesta.dastlauncher.feature.home.ui.AppRow
import dev.sebesta.dastlauncher.feature.home.ui.PrivateSpaceHeader
import dev.sebesta.dastlauncher.feature.home.ui.RowLayer
import dev.sebesta.dastlauncher.feature.home.ui.previewEnvironment
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The private section at the end of the list: locked, only the header; unlocked, the header and its app
 * with the private badge. Light and dark.
 *
 * Record with `./gradlew :feature:home:recordRoborazziDebug`.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp-xhdpi")
internal class PrivateSpaceSectionScreenshotTest(private val variant: ScreenshotVariant) {
    @get:Rule
    val composeRule = createComposeRule()

    private var hostView: View? = null

    @Test
    fun matchesGolden() {
        val vault = PreviewData.entry("Vault", "V", ProfileKind.Private, PreviewData.PRIVATE_SERIAL)
        composeRule.setContent {
            val hostComposeView = LocalView.current
            SideEffect { hostView = hostComposeView }
            val density = LocalDensity.current
            val scope = rememberCoroutineScope()
            CompositionLocalProvider(
                LocalDensity provides Density(density.density, fontScale = variant.fontScale),
                LocalLayoutDirection provides variant.layoutDirection,
            ) {
                DastLauncherTheme(
                    darkTheme = variant.darkTheme,
                    colorSource = ColorSource.Seed(
                        variant.seedColorArgb?.let { Color(it.toInt()) } ?: DefaultSeedColor,
                    ),
                    wallpaper = variant.wallpaper,
                    reducedMotion = false,
                ) {
                    Column(
                        // Home draws the section on the wallpaper, so the stand-in wallpaper and its hint go behind it.
                        modifier = Modifier.fillMaxWidth().background(variant.wallpaperPaint)
                            .padding(Spacing.Medium)
                            .testTag(SCREEN_TAG),
                    ) {
                        PrivateSpaceHeader(isLocked = true, alpha = { 1f }, onLockChange = {})
                        PrivateSpaceHeader(
                            isLocked = false,
                            alpha = { 1f },
                            onLockChange = {},
                            offersSettings = true,
                            onInstallApps = {},
                            onOpenSettings = {},
                        )
                        AppRow(
                            app = vault,
                            layer = RowLayer.AppList,
                            environment = previewEnvironment(scope, ThumbSide.Right),
                            alpha = { 1f },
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
        composeRule.onNodeWithTag(SCREEN_TAG).captureRoboImageWhenSettled(
            filePath = "src/test/screenshots/PrivateSpaceSection_${variant.name}.png",
            roborazziOptions = screenshotOptions(),
            waitForIdle = composeRule::waitForIdle,
        )
    }

    companion object {
        private const val SCREEN_TAG = "screen"

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun parameters(): List<Array<Any>> = listOf(ScreenshotVariant.Light, ScreenshotVariant.Dark)
            .map { arrayOf(it) }
    }
}
