package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.catalog.OnSampleWallpaper
import dev.sebesta.dastlauncher.core.designsystem.catalog.OnSurface
import dev.sebesta.dastlauncher.core.designsystem.preview.PreviewTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DefaultSeedColor
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.WallpaperCardSurface
import dev.sebesta.dastlauncher.core.testing.ScreenshotVariant
import dev.sebesta.dastlauncher.core.testing.captureRoboImageWhenSettled
import dev.sebesta.dastlauncher.core.testing.screenshotOptions
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Screenshot goldens for Wave 1 segmented components and translucent wallpaper card surface.
 *
 * Record with `./gradlew :core:designsystem:recordRoborazziDebug`.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h1600dp-xhdpi")
internal class SegmentedComponentsScreenshotTest(
    private val fixture: Fixture,
    private val variant: ScreenshotVariant,
) {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun matchesGolden() {
        composeRule.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(density.density, fontScale = variant.fontScale),
                LocalLayoutDirection provides variant.layoutDirection,
            ) {
                PreviewTheme(
                    darkTheme = variant.darkTheme,
                    seedColor = variant.seedColorArgb?.let { Color(it.toInt()) } ?: DefaultSeedColor,
                ) {
                    Surface {
                        Column(modifier = Modifier.fillMaxWidth().testTag(SPECIMEN_TAG)) {
                            fixture.Render()
                        }
                    }
                }
            }
        }
        composeRule.onNodeWithTag(SPECIMEN_TAG).captureRoboImageWhenSettled(
            filePath = "src/test/screenshots/${fixture.label}_${variant.name}.png",
            roborazziOptions = screenshotOptions(),
            waitForIdle = composeRule::waitForIdle,
        )
    }

    enum class Fixture(val label: String) {
        SegmentedCardGroupFixture("SegmentedCardGroup"),
        ConnectedButtonGroupFixture("ConnectedButtonGroup"),
        WallpaperCardSurfaceFixture("WallpaperCardSurface"),
        ;

        @Composable
        fun Render() {
            when (this) {
                SegmentedCardGroupFixture -> SegmentedCardGroupSpecimen()
                ConnectedButtonGroupFixture -> ConnectedButtonGroupSpecimen()
                WallpaperCardSurfaceFixture -> WallpaperCardSurfaceSpecimen()
            }
        }
    }

    companion object {
        private const val SPECIMEN_TAG = "segmented-specimen"

        private val STANDARD_VARIANTS = listOf(
            ScreenshotVariant.Light,
            ScreenshotVariant.Dark,
            ScreenshotVariant.FontScale200,
            ScreenshotVariant.Rtl,
        )

        private val WALLPAPER_VARIANTS = listOf(
            ScreenshotVariant.Light,
            ScreenshotVariant.Dark,
        )

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0} {1}")
        fun parameters(): List<Array<Any>> = buildList {
            STANDARD_VARIANTS.forEach { variant ->
                add(arrayOf(Fixture.SegmentedCardGroupFixture, variant))
                add(arrayOf(Fixture.ConnectedButtonGroupFixture, variant))
            }
            WALLPAPER_VARIANTS.forEach { variant ->
                add(arrayOf(Fixture.WallpaperCardSurfaceFixture, variant))
            }
        }
    }
}

@Composable
private fun SegmentedCardGroupSpecimen() {
    OnSurface {
        Column(
            modifier = Modifier.padding(Spacing.Large),
            verticalArrangement = Arrangement.spacedBy(Spacing.Large),
        ) {
            SegmentedCardGroup {
                item { SettingsValueRow(title = "Theme", value = "Follow the system", onClick = {}) }
                item {
                    SettingsSwitchRow(
                        title = "Pitch black",
                        summary = "Use pure black surfaces in dark theme",
                        checked = true,
                        onCheckedChange = {},
                    )
                }
                item { SettingsNavigationRow(title = "Icon shape", summary = "Circle", onClick = {}) }
                item {
                    SettingsSwitchRow(
                        title = "Themed icons",
                        summary = "A summary long enough to wrap onto three lines, so the icon and the switch " +
                            "show where they sit beside a tall row",
                        checked = false,
                        onCheckedChange = {},
                        icon = rememberVectorPainter(OutlinedStarVector),
                    )
                }
            }
            SegmentedCardGroup {
                item { SettingsNavigationRow(title = "Single item card", onClick = {}) }
            }
        }
    }
}

@Composable
private fun ConnectedButtonGroupSpecimen() {
    OnSurface {
        Column(
            modifier = Modifier.padding(Spacing.Large),
            verticalArrangement = Arrangement.spacedBy(Spacing.Large),
        ) {
            ConnectedButtonGroup(
                options = listOf("Auto", "Light", "Dark"),
                selected = "Light",
                onSelect = {},
                label = { it },
                icon = { _, isSelected ->
                    Icon(
                        imageVector = if (isSelected) FilledStarVector else OutlinedStarVector,
                        contentDescription = null,
                        modifier = Modifier.size(Sizes.RowIcon),
                    )
                },
            )
            ConnectedButtonGroup(
                options = listOf("Favourite", "Folder", "Edit", "Hide"),
                selected = "Favourite",
                onSelect = {},
                label = { it },
                icon = { option, isSelected ->
                    if (option == "Favourite") {
                        Icon(
                            imageVector = if (isSelected) FilledStarVector else OutlinedStarVector,
                            contentDescription = null,
                            modifier = Modifier.size(Sizes.RowIcon),
                        )
                    }
                },
            )
            ConnectedButtonGroup(
                options = listOf("Left", "Right"),
                selected = "Right",
                onSelect = {},
                label = { it },
            )
        }
    }
}

@Composable
private fun WallpaperCardSurfaceSpecimen() {
    OnSampleWallpaper {
        WallpaperCardSurface(modifier = Modifier.padding(Spacing.Large)) {
            InlineBanner(
                title = "Welcome to DastLauncher",
                message = "Choose your favourites and theme style in settings.",
                confirmLabel = "Open settings",
                onConfirm = {},
                dismissLabel = "Dismiss",
                onDismiss = {},
                backdrop = Backdrop.Wallpaper,
            )
        }
    }
}

private val FilledStarVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "StarFilled",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(12f, 17.27f)
            lineTo(18.18f, 21f)
            lineTo(16.54f, 13.97f)
            lineTo(22f, 9.24f)
            lineTo(14.81f, 8.63f)
            lineTo(12f, 2f)
            lineTo(9.19f, 8.63f)
            lineTo(2f, 9.24f)
            lineTo(7.46f, 13.97f)
            lineTo(5.82f, 21f)
            close()
        }
    }.build()
}

private val OutlinedStarVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "StarOutlined",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(22f, 9.24f)
            lineTo(14.81f, 8.62f)
            lineTo(12f, 2f)
            lineTo(9.19f, 8.63f)
            lineTo(2f, 9.24f)
            lineTo(7.46f, 13.97f)
            lineTo(5.82f, 21f)
            lineTo(12f, 17.27f)
            lineTo(18.18f, 21f)
            lineTo(16.55f, 13.97f)
            close()
            moveTo(12f, 15.4f)
            lineTo(8.24f, 17.67f)
            lineTo(9.24f, 13.39f)
            lineTo(5.92f, 10.51f)
            lineTo(10.3f, 10.13f)
            lineTo(12f, 6.1f)
            lineTo(13.71f, 10.14f)
            lineTo(18.09f, 10.52f)
            lineTo(14.77f, 13.4f)
            lineTo(15.77f, 17.68f)
            close()
        }
    }.build()
}
