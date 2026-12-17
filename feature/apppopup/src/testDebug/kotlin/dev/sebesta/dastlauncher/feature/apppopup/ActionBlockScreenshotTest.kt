package dev.sebesta.dastlauncher.feature.apppopup

import android.view.View
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.test.captureToImage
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
import dev.sebesta.dastlauncher.feature.apppopup.logic.SheetAction
import dev.sebesta.dastlauncher.feature.apppopup.ui.ActionBlock
import dev.sebesta.dastlauncher.feature.apppopup.ui.ActionItem
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Records the action block on its own: the full app action set at 1x, at 200 % font scale, in dark at
 * 200 % font scale and in a seeded colour scheme, and the same set with long Czech labels, whose longest words
 * are as wide as the English "favourites" at 1x.
 *
 * Record with `./gradlew :feature:apppopup:recordRoborazziDebug`; any other test run compares against the goldens
 * in `src/test/screenshots`.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp-xhdpi")
internal class ActionBlockScreenshotTest {
    @get:Rule
    val composeRule = createComposeRule()

    private var hostView: View? = null

    @Test
    fun fullAt1x() {
        capture("ActionBlock_Full_Light.png") { FullActions() }
    }

    @Test
    fun fullAt200Percent() {
        capture("ActionBlock_Full_FontScale200.png", fontScale = 2f) { FullActions() }
    }

    @Test
    fun fullAtDark200Percent() {
        capture("ActionBlock_Full_DarkFontScale200.png", fontScale = 2f, darkTheme = true) { FullActions() }
    }

    @Test
    fun fullSeedColour() {
        capture("ActionBlock_Full_SeedColour.png", seedColorArgb = ScreenshotVariant.SeedColour.seedColorArgb) {
            FullActions()
        }
    }

    @Test
    fun longCzechLabelsAt1x() {
        capture("ActionBlock_CzechLong_Light.png") { CzechActions() }
    }

    private fun capture(
        fileName: String,
        fontScale: Float = 1f,
        darkTheme: Boolean = false,
        seedColorArgb: Long? = null,
        content: @Composable () -> Unit,
    ) {
        composeRule.setContent {
            val hostComposeView = LocalView.current
            SideEffect { hostView = hostComposeView }
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = fontScale)) {
                DastLauncherTheme(
                    darkTheme = darkTheme,
                    colorSource = ColorSource.Seed(
                        seedColorArgb?.let { Color(it.toInt()) } ?: DefaultSeedColor,
                    ),
                    wallpaper = WallpaperHint.NoColors,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background)
                            .testTag(SCREEN_TAG),
                    ) {
                        content()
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
            filePath = "src/test/screenshots/$fileName",
            roborazziOptions = screenshotOptions(),
            waitForIdle = composeRule::waitForIdle,
        )
    }

    @Composable
    private fun FullActions() {
        ActionBlock(
            items = listOf(
                ActionItem(
                    SheetAction.RemoveFavourite,
                    stringResource(R.string.apppopup_remove_favourite),
                    Icons.Filled.Star,
                ),
                ActionItem(SheetAction.Folder, stringResource(R.string.apppopup_folder), Icons.Filled.Folder),
                ActionItem(SheetAction.Edit, stringResource(R.string.apppopup_edit), Icons.Filled.Edit),
                ActionItem(SheetAction.Hide, stringResource(R.string.apppopup_hide), Icons.Filled.VisibilityOff),
                ActionItem(SheetAction.AppInfo, stringResource(R.string.apppopup_app_info), Icons.Filled.Info),
                ActionItem(SheetAction.Uninstall, stringResource(R.string.apppopup_uninstall), Icons.Filled.Delete),
            ),
            onAction = {},
        )
    }

    @Composable
    private fun CzechActions() {
        ActionBlock(
            items = listOf(
                ActionItem(SheetAction.RemoveFavourite, "Odebrat z oblíbených", Icons.Filled.Star),
                ActionItem(SheetAction.Folder, "Složka", Icons.Filled.Folder),
                ActionItem(SheetAction.Edit, "Upravit", Icons.Filled.Edit),
                ActionItem(SheetAction.Hide, "Skrýt", Icons.Filled.VisibilityOff),
                ActionItem(SheetAction.AppInfo, "Informace o aplikaci", Icons.Filled.Info),
                ActionItem(SheetAction.Uninstall, "Odinstalovat", Icons.Filled.Delete),
            ),
            onAction = {},
        )
    }

    private companion object {
        const val SCREEN_TAG = "screen"
    }
}
