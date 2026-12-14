package dev.sebesta.dastlauncher.feature.widgets

import android.appwidget.AppWidgetProviderInfo
import android.content.ComponentName
import android.graphics.Bitmap
import android.graphics.Color
import android.os.Process
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Density
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.testing.ScreenshotVariant
import dev.sebesta.dastlauncher.core.testing.captureRoboImageWhenSettled
import dev.sebesta.dastlauncher.core.testing.screenshotOptions
import dev.sebesta.dastlauncher.data.widgets.WidgetProfileKind
import dev.sebesta.dastlauncher.feature.widgets.bind.ProviderSelection
import dev.sebesta.dastlauncher.feature.widgets.picker.WidgetPreview
import dev.sebesta.dastlauncher.feature.widgets.picker.WidgetProviderGroup
import dev.sebesta.dastlauncher.feature.widgets.picker.WidgetProviderItem
import dev.sebesta.dastlauncher.feature.widgets.picker.WidgetSizeHint
import dev.sebesta.dastlauncher.feature.widgets.picker.pickerGroupKey
import dev.sebesta.dastlauncher.feature.widgets.ui.WidgetPickerContent
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Records the widget picker with suggestions and one expanded app, plus the search field with the rail hidden.
 * At rest covers light, dark, 200 % font scale and RTL. Record with `./gradlew :feature:widgets:recordRoborazziDebug`.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h720dp-xhdpi")
internal class WidgetPickerScreenshotTest(
    private val scene: PickerScene,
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
                DastLauncherTheme(darkTheme = variant.darkTheme) {
                    Surface(
                        color = MaterialTheme.colorScheme.background,
                        modifier = Modifier.fillMaxWidth().testTag(SCREEN_TAG),
                    ) {
                        scene.Content()
                    }
                }
            }
        }
        composeRule.onNodeWithTag(SCREEN_TAG).captureRoboImageWhenSettled(
            filePath = "src/test/screenshots/WidgetPicker${scene.name}_${variant.name}.png",
            roborazziOptions = screenshotOptions(),
            waitForIdle = { composeRule.waitForIdle() },
        )
    }

    internal enum class PickerScene {
        AtRest,
        Searching,
    }

    @Composable
    private fun PickerScene.Content() {
        val preview = remember { previewImage() }
        when (this) {
            PickerScene.AtRest -> {
                val groups = sampleGroups()
                val clock = groups.first { it.packageName == "com.clock" }
                WidgetPickerContent(
                    state = WidgetPickerState(
                        query = "",
                        groups = groups,
                        expandedGroupKey = clock.pickerGroupKey(),
                    ),
                    onQueryChange = {},
                    onToggleGroup = {},
                    loadPreview = { preview },
                    onSelect = {},
                )
            }

            PickerScene.Searching -> WidgetPickerContent(
                state = WidgetPickerState(
                    query = "Cal",
                    groups = sampleGroups().filter { it.appLabel.contains("Cal", ignoreCase = true) },
                ),
                onQueryChange = {},
                onToggleGroup = {},
                loadPreview = { preview },
                onSelect = {},
            )
        }
    }

    private companion object {
        const val SCREEN_TAG = "screen"

        fun sampleGroups(): List<WidgetProviderGroup> = listOf(
            group("Alza", "com.alza", "Alza clock", Color.rgb(21, 101, 192)),
            group("Browser", "com.browser", "Tabs", Color.rgb(46, 125, 50)),
            group("Calendar", "com.calendar", "Agenda", Color.rgb(239, 108, 0)),
            group("Clock", "com.clock", "Analog", Color.rgb(106, 27, 154)),
        )

        fun previewImage(): WidgetPreview.Image {
            val bitmap = Bitmap.createBitmap(96, 64, Bitmap.Config.ARGB_8888)
            bitmap.eraseColor(Color.rgb(26, 115, 232))
            return WidgetPreview.Image(bitmap)
        }

        fun group(appLabel: String, packageName: String, widgetLabel: String, iconColor: Int): WidgetProviderGroup {
            val info = AppWidgetProviderInfo().also {
                it.provider = ComponentName(packageName, "$packageName.Widget")
            }
            val icon = Bitmap.createBitmap(32, 32, Bitmap.Config.ARGB_8888).apply { eraseColor(iconColor) }
            return WidgetProviderGroup(
                appLabel = appLabel,
                packageName = packageName,
                profile = Process.myUserHandle(),
                profileKind = WidgetProfileKind.Personal,
                providers = listOf(
                    WidgetProviderItem(
                        selection = ProviderSelection(
                            info = info,
                            profile = Process.myUserHandle(),
                            label = widgetLabel,
                            heightDp = 120,
                        ),
                        sizeHint = WidgetSizeHint.Cells(2, 1),
                    ),
                ),
                icon = icon,
            )
        }

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0} {1}")
        fun parameters(): List<Array<Any>> {
            val atRest = listOf(
                ScreenshotVariant.Light,
                ScreenshotVariant.Dark,
                ScreenshotVariant.FontScale200,
                ScreenshotVariant.Rtl,
            ).map { variant -> arrayOf<Any>(PickerScene.AtRest, variant) }
            val searching = listOf(ScreenshotVariant.Light, ScreenshotVariant.Dark).map { variant ->
                arrayOf<Any>(PickerScene.Searching, variant)
            }
            return atRest + searching
        }
    }
}
