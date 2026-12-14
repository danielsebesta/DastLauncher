package dev.sebesta.dastlauncher.feature.widgets

import android.appwidget.AppWidgetProviderInfo
import android.content.ComponentName
import android.os.Process
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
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
import dev.sebesta.dastlauncher.feature.widgets.ui.WidgetPickerContent
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Records the widget picker list at rest (letter rail visible) and while searching (rail hidden), light and dark.
 * Record with `./gradlew :feature:widgets:recordRoborazziDebug`.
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
            DastLauncherTheme(darkTheme = variant.darkTheme) {
                Surface(
                    color = MaterialTheme.colorScheme.background,
                    modifier = Modifier.fillMaxWidth().testTag(SCREEN_TAG),
                ) {
                    scene.Content()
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
        when (this) {
            PickerScene.AtRest -> WidgetPickerContent(
                state = WidgetPickerState(query = "", groups = sampleGroups()),
                onQueryChange = {},
                loadPreview = { WidgetPreview.None },
                onSelect = {},
            )

            PickerScene.Searching -> WidgetPickerContent(
                state = WidgetPickerState(
                    query = "Cal",
                    groups = sampleGroups().filter { it.appLabel.contains("Cal", ignoreCase = true) },
                ),
                onQueryChange = {},
                loadPreview = { WidgetPreview.None },
                onSelect = {},
            )
        }
    }

    private companion object {
        const val SCREEN_TAG = "screen"

        fun sampleGroups(): List<WidgetProviderGroup> = listOf(
            group("Alza", "com.alza", "Alza clock"),
            group("Browser", "com.browser", "Tabs"),
            group("Calendar", "com.calendar", "Agenda"),
            group("Clock", "com.clock", "Analog"),
        )

        fun group(appLabel: String, packageName: String, widgetLabel: String): WidgetProviderGroup {
            val info = AppWidgetProviderInfo().also {
                it.provider = ComponentName(packageName, "$packageName.Widget")
            }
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
            )
        }

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0} {1}")
        fun parameters(): List<Array<Any>> = PickerScene.entries.flatMap { scene ->
            listOf(ScreenshotVariant.Light, ScreenshotVariant.Dark).map { variant -> arrayOf(scene, variant) }
        }
    }
}
