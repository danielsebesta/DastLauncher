package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import android.view.View
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Density
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.theme.ColorSource
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DefaultSeedColor
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.WallpaperHint
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.core.testing.ScreenshotVariant
import dev.sebesta.dastlauncher.core.testing.awaitFirstFrame
import dev.sebesta.dastlauncher.core.testing.captureRoboImageWhenSettled
import dev.sebesta.dastlauncher.core.testing.screenshotOptions
import dev.sebesta.dastlauncher.feature.settings.onboarding.ui.demo.GestureDemo
import dev.sebesta.dastlauncher.feature.settings.onboarding.ui.demo.GestureLesson
import dev.sebesta.dastlauncher.feature.settings.onboarding.wizard.AccessDecision
import dev.sebesta.dastlauncher.feature.settings.onboarding.wizard.AccessKind
import dev.sebesta.dastlauncher.feature.settings.onboarding.wizard.AccessState
import dev.sebesta.dastlauncher.feature.settings.onboarding.wizard.RestrictedGuide
import dev.sebesta.dastlauncher.feature.settings.onboarding.wizard.WizardOrigin
import dev.sebesta.dastlauncher.feature.settings.onboarding.wizard.WizardState
import dev.sebesta.dastlauncher.feature.settings.onboarding.wizard.WizardStep
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w393dp-h852dp-xhdpi")
internal class WizardScreenshotTest(
    private val state: ScreenState,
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
                DastLauncherTheme(
                    darkTheme = variant.darkTheme,
                    colorSource = ColorSource.Seed(
                        variant.seedColorArgb?.let { Color(it.toInt()) } ?: DefaultSeedColor,
                    ),
                    wallpaper = WallpaperHint.NoColors,
                    reducedMotion = true,
                ) {
                    Box(modifier = Modifier.fillMaxSize().testTag(SCREEN_TAG)) {
                        WizardFrame(state.state, onBack = {}, onClose = null) { WizardSample(state) }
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
            filePath = "src/test/screenshots/Wizard${state.name}_${variant.name}.png",
            roborazziOptions = screenshotOptions(),
            waitForIdle = composeRule::waitForIdle,
        )
    }

    internal enum class ScreenState(val state: WizardState) {
        Welcome(WizardState()),
        OriginOther(WizardState(step = WizardStep.Origin, origin = WizardOrigin.OtherLauncher)),
        Gestures(WizardState(step = WizardStep.Gestures, origin = WizardOrigin.Fresh)),
        Look(WizardState(step = WizardStep.Look, origin = WizardOrigin.Fresh)),
        HomeRefused(WizardState(step = WizardStep.HomeApp, origin = WizardOrigin.Fresh, homeDeclines = 1)),
        HomeDone(WizardState(step = WizardStep.HomeApp, origin = WizardOrigin.Fresh, isHomeApp = true)),
        AccessOpen(accessStep(AccessKind.entries.map { AccessState(it) })),
        AccessMixed(
            accessStep(
                listOf(
                    AccessState(
                        AccessKind.Notifications,
                        decision = AccessDecision.Wanted,
                        attempts = 1,
                        guide = RestrictedGuide.Likely,
                    ),
                    AccessState(AccessKind.Usage, granted = true),
                    AccessState(AccessKind.Calendar, decision = AccessDecision.NotNow),
                ),
            ),
        ),
    }

    companion object {
        private const val SCREEN_TAG = "screen"

        private fun accessStep(access: List<AccessState>) =
            WizardState(step = WizardStep.Access, origin = WizardOrigin.Fresh, isHomeApp = true, access = access)

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0} {1}")
        fun parameters(): List<Array<Any>> = ScreenState.entries.flatMap { screen ->
            listOf(
                ScreenshotVariant.Light,
                ScreenshotVariant.Dark,
                ScreenshotVariant.FontScale200,
                ScreenshotVariant.Rtl,
            ).map { variant -> arrayOf(screen, variant) }
        }
    }
}

@Composable
private fun WizardSample(screen: WizardScreenshotTest.ScreenState) {
    val state = screen.state
    when (state.step) {
        WizardStep.Welcome -> WelcomeStep({
        }, { text, demo -> GestureDemo(GestureLesson.Swipe, sampleApps, {}, text, demo) })

        WizardStep.Origin -> OriginStep(state.origin, false, {}, {}, {})

        WizardStep.Gestures -> GesturesStep(sampleApps, {})

        WizardStep.Look -> LookStep(AppIconShape.SoftBurst, sampleApps, {}, {})

        WizardStep.HomeApp -> HomeAppStep(state, {}, {}, {})

        WizardStep.Access -> AccessStep(state, {}, {}, {}, {})

        WizardStep.Favourites -> Unit
    }
}

private val sampleApps = listOf("Phone", "Messages", "Camera", "Browser", "Maps", "Music").map { label ->
    AppEntry(
        id = AppEntryId("com.example.$label", "Main", 0),
        label = label,
        profileKind = ProfileKind.Personal,
        section = label.take(1),
    )
}
