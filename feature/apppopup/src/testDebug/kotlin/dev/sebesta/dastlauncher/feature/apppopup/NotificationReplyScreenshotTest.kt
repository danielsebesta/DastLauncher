package dev.sebesta.dastlauncher.feature.apppopup

import android.view.View
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.Density
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.shape.ProvideAppIconShape
import dev.sebesta.dastlauncher.core.designsystem.theme.ColorSource
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DefaultSeedColor
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.WallpaperHint
import dev.sebesta.dastlauncher.core.testing.ScreenshotVariant
import dev.sebesta.dastlauncher.core.testing.awaitFirstFrame
import dev.sebesta.dastlauncher.core.testing.captureRoboImageWhenSettled
import dev.sebesta.dastlauncher.core.testing.screenshotOptions
import dev.sebesta.dastlauncher.core.ui.notifications.LocalNotificationPictureLoader
import dev.sebesta.dastlauncher.feature.apppopup.ui.RowNotificationsBlock
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "cs-w360dp-h1600dp-xhdpi")
internal class NotificationReplyScreenshotTest(
    private val step: Step,
    private val variant: ScreenshotVariant,
) {
    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var focus: FocusManager

    @Test
    fun matchesGolden() = capture(step.name, variant) {
        focus = LocalFocusManager.current
        RowNotificationsBlock(
            notifications = NotificationScene.Chats.notifications.take(1),
            nowMillis = NOW,
            onEvent = {},
            modifier = Modifier.padding(vertical = Spacing.Medium),
            replies = step.status?.let { mapOf("alice" to it) }.orEmpty(),
        )
    }

    private fun openReply() {
        composeRule.onNodeWithText("Odpovědět").performSemanticsAction(SemanticsActions.OnClick)
        composeRule.onNode(hasSetTextAction()).performTextInput("Budu tam, lístky zaplatím")
        composeRule.runOnIdle { focus.clearFocus() }
    }

    internal enum class Step(val status: ReplyStatus?) {
        Typing(null),
        Sent(ReplyStatus.Sent),
    }

    private fun capture(name: String, variant: ScreenshotVariant, content: @Composable () -> Unit) {
        var hostView: View? = null
        composeRule.setContent {
            val hostComposeView = LocalView.current
            SideEffect { hostView = hostComposeView }
            CompositionLocalProvider(
                LocalDensity provides Density(LocalDensity.current.density, fontScale = variant.fontScale),
                LocalLayoutDirection provides variant.layoutDirection,
                LocalNotificationPictureLoader provides PortraitLoader,
            ) {
                DastLauncherTheme(
                    darkTheme = variant.darkTheme,
                    colorSource = ColorSource.Seed(DefaultSeedColor),
                    wallpaper = WallpaperHint.NoColors,
                    reducedMotion = true,
                ) {
                    ProvideAppIconShape(AppIconShape.Circle) {
                        Surface(
                            modifier = Modifier.testTag(TAG).fillMaxWidth(),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        ) { content() }
                    }
                }
            }
        }
        if (step == Step.Typing) openReply()
        awaitFirstFrame(
            waitForIdle = composeRule::waitForIdle,
            capture = { composeRule.onNodeWithTag(TAG).captureToImage().asAndroidBitmap() },
            redraw = { composeRule.runOnUiThread { hostView?.rootView?.invalidate() } },
        )
        composeRule.onNodeWithTag(TAG).captureRoboImageWhenSettled(
            filePath = "src/test/screenshots/NotificationReply_${name}_${variant.name}.png",
            roborazziOptions = screenshotOptions(),
            waitForIdle = composeRule::waitForIdle,
        )
    }

    companion object {
        private const val TAG = "cards"

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0} {1}")
        fun parameters(): List<Array<Any>> = Step.entries.flatMap { step ->
            listOf(
                ScreenshotVariant.Light,
                ScreenshotVariant.Dark,
                ScreenshotVariant.FontScale200,
                ScreenshotVariant.Rtl,
            ).map { variant -> arrayOf(step, variant) }
        }
    }
}
