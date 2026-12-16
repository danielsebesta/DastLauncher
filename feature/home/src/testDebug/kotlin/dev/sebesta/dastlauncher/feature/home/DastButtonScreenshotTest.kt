package dev.sebesta.dastlauncher.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import dev.sebesta.dastlauncher.core.designsystem.theme.ColorSource
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DefaultSeedColor
import dev.sebesta.dastlauncher.core.gestures.BoundAppProfile
import dev.sebesta.dastlauncher.core.gestures.GestureAction
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.core.testing.ScreenshotVariant
import dev.sebesta.dastlauncher.core.testing.captureRoboImageWhenSettled
import dev.sebesta.dastlauncher.core.testing.screenshotOptions
import dev.sebesta.dastlauncher.data.settings.DastButtonAction
import dev.sebesta.dastlauncher.data.settings.DastButtonSlot
import dev.sebesta.dastlauncher.feature.home.dastbutton.DastButtonState
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import dev.sebesta.dastlauncher.feature.home.ui.DastButton
import dev.sebesta.dastlauncher.feature.home.ui.DastQuickPickContent
import dev.sebesta.dastlauncher.feature.home.ui.HomeTokens
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Records the Dast Button (parity L7, X5) in each icon state over the wallpaper stand-in, on both thumb sides, and
 * its long-press chooser.
 *
 * Record with `./gradlew :feature:home:recordRoborazziDebug --tests "*DastButtonScreenshotTest*"`.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h720dp-xhdpi")
internal class DastButtonScreenshotTest(
    private val scene: Scene,
    private val variant: ScreenshotVariant,
) {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun matchesGolden() {
        composeRule.setContent { GoldenContent() }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag(SCREEN_TAG).captureRoboImageWhenSettled(
            filePath = "src/test/screenshots/DastButton_${scene.name}_${variant.name}.png",
            roborazziOptions = screenshotOptions(),
            waitForIdle = composeRule::waitForIdle,
        )
    }

    /** The frame under test: the Dast Button in its corner, or the long-press chooser. */
    @Composable
    private fun GoldenContent() {
        val density = LocalDensity.current
        CompositionLocalProvider(
            LocalDensity provides Density(density.density, fontScale = variant.fontScale),
            LocalLayoutDirection provides variant.layoutDirection,
        ) {
            DastLauncherTheme(
                darkTheme = variant.darkTheme,
                pitchBlack = variant.pitchBlack,
                colorSource = ColorSource.Seed(
                    variant.seedColorArgb?.let { Color(it.toInt()) } ?: DefaultSeedColor,
                ),
                wallpaper = variant.wallpaper,
                reducedMotion = false,
            ) {
                if (scene == Scene.Chooser || scene == Scene.ChooserSwipeUp) {
                    // The sheet's own container, which also gives the body the sheet's content colour.
                    Surface(
                        modifier = Modifier.fillMaxSize().testTag(SCREEN_TAG),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                    ) {
                        DastQuickPickContent(
                            state = scene.state,
                            onPick = { _, _ -> },
                            onMoreInSettings = {},
                            initialSlot = scene.slot,
                        )
                    }
                } else {
                    // The thumb side is a physical edge: home lays its surface out left to right in every
                    // language, so the corner never mirrors with RTL. The app action draws its monogram, as
                    // no icon loader is provided.
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(variant.wallpaperPaint)
                                .testTag(SCREEN_TAG),
                        ) {
                            DastButton(
                                state = scene.state,
                                onAction = {},
                                onChoose = {},
                                modifier = Modifier
                                    .align(
                                        if (scene.thumbSide == ThumbSide.Right) {
                                            Alignment.BottomEnd
                                        } else {
                                            Alignment.BottomStart
                                        },
                                    )
                                    .padding(
                                        horizontal = HomeTokens.ActionButtonSideMargin,
                                        vertical = HomeTokens.ActionButtonBottomMargin,
                                    ),
                            )
                        }
                    }
                }
            }
        }
    }

    internal enum class Scene(
        val state: DastButtonState,
        val variants: List<ScreenshotVariant>,
        val thumbSide: ThumbSide = ThumbSide.Right,
        val slot: DastButtonSlot = DastButtonSlot.Tap,
    ) {

        Search(DastButtonState(), ALL),
        SearchThumbLeft(DastButtonState(), listOf(ScreenshotVariant.Light, ScreenshotVariant.Rtl), ThumbSide.Left),
        FlashlightOff(DastButtonState(tap = DastButtonAction.Flashlight), THEMES),
        FlashlightOn(DastButtonState(tap = DastButtonAction.Flashlight, torchOn = true), THEMES),
        Camera(DastButtonState(tap = DastButtonAction.Camera), THEMES),
        NotificationSummary(DastButtonState(tap = DastButtonAction.NotificationSummary), THEMES),
        QuickActions(DastButtonState(tap = DastButtonAction.QuickActions), THEMES),
        LockScreen(DastButtonState(tap = DastButtonAction.LockScreen), THEMES),
        App(
            DastButtonState(
                tap = DastButtonAction.OpenApp(
                    GestureAction.OpenApp(
                        PreviewData.apps.first().id.packageName,
                        PreviewData.apps.first().id.activityName,
                        BoundAppProfile.Personal,
                    ),
                ),
                tapApp = PreviewData.apps.first(),
            ),
            THEMES,
        ),
        Chooser(DastButtonState(tap = DastButtonAction.Flashlight), ALL),
        ChooserSwipeUp(
            DastButtonState(swipeUp = DastButtonAction.Nothing),
            listOf(ScreenshotVariant.Light),
            slot = DastButtonSlot.SwipeUp,
        ),
    }

    companion object {
        private const val SCREEN_TAG = "screen"

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0} {1}")
        fun parameters(): List<Array<Any>> = Scene.entries.flatMap { scene ->
            scene.variants.map { variant -> arrayOf(scene, variant) }
        }
    }
}

private val THEMES = listOf(ScreenshotVariant.Light, ScreenshotVariant.Dark)
private val ALL = listOf(
    ScreenshotVariant.Light,
    ScreenshotVariant.Dark,
    ScreenshotVariant.FontScale200,
    ScreenshotVariant.Rtl,
)
