package dev.sebesta.dastlauncher.feature.settings.modes

import android.view.View
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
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
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.WallpaperHint
import dev.sebesta.dastlauncher.core.model.ActiveMode
import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.core.model.ModeActivation
import dev.sebesta.dastlauncher.core.model.ModeSchedule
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

@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h900dp-xhdpi")
internal class ModesScreenshotTest(
    private val screen: ModesScreen,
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
                    colorSource = ColorSource.Seed(DefaultSeedColor),
                    wallpaper = WallpaperHint.NoColors,
                    reducedMotion = false,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background)
                            .testTag(PAGE_TAG),
                    ) {
                        screen.content()
                    }
                }
            }
        }
        val node = composeRule.onNodeWithTag(PAGE_TAG)
        awaitFirstFrame(
            waitForIdle = composeRule::waitForIdle,
            capture = { node.captureToImage().asAndroidBitmap() },
            redraw = { composeRule.runOnUiThread { hostView?.rootView?.invalidate() } },
        )
        node.captureRoboImageWhenSettled(
            filePath = "src/test/screenshots/Modes${screen.name}_${variant.name}.png",
            roborazziOptions = screenshotOptions(),
            waitForIdle = composeRule::waitForIdle,
        )
    }

    internal enum class ModesScreen(val content: @Composable () -> Unit) {
        Empty({ ModesSettingsContent(ModesUiState(nfcAvailable = true), {}, {}, {}, {}) }),
        BindTag({ BindTagPrompt(BindTagStep.Waiting, onOpenNfcSettings = {}, onDismiss = {}) }),
        List({ ModesSettingsContent(listState, {}, {}, {}, {}) }),
        Editor({
            ModeEditorContent(
                draft = work,
                onDraftChange = {},
                activeModeId = work.id,
                nfcAvailable = true,
                onPickFavourites = {},
                onPickHide = {},
                onChooseWallpaper = {},
                onBindTag = {},
                onSave = {},
                onDelete = {},
            )
        }),
        NewMode({
            ModeEditorContent(
                draft = LauncherMode(id = "new", name = ""),
                onDraftChange = {},
                activeModeId = null,
                nfcAvailable = true,
                onPickFavourites = {},
                onPickHide = {},
                onChooseWallpaper = {},
                onBindTag = {},
                onSave = {},
                onDelete = {},
                canDelete = false,
            )
        }),
    }

    companion object {
        private const val PAGE_TAG = "modes_page"

        private val work = LauncherMode(
            id = "work",
            name = "Work",
            wallpaperRef = "wallpaper",
            schedule = ModeSchedule(days = setOf(1, 2, 3, 4, 5), startMinute = 9 * 60, endMinute = 17 * 60),
            nfcTagId = "tag",
            followsDoNotDisturb = true,
        )
        private val evening = LauncherMode(
            id = "evening",
            name = "Evening",
            schedule = ModeSchedule(days = setOf(1, 2, 3, 4, 5, 6, 7), startMinute = 21 * 60, endMinute = 7 * 60),
        )
        private val quiet = LauncherMode(id = "quiet", name = "Quiet", followsDoNotDisturb = true)
        private val listState = ModesUiState(
            modes = listOf(work, evening, quiet),
            active = ActiveMode(work, ModeActivation.Schedule),
            nfcAvailable = true,
        )

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}_{1}")
        fun parameters(): List<Array<Any>> = ModesScreen.entries.flatMap { screen ->
            listOf(ScreenshotVariant.Light, ScreenshotVariant.Dark).map { arrayOf<Any>(screen, it) }
        }
    }
}
