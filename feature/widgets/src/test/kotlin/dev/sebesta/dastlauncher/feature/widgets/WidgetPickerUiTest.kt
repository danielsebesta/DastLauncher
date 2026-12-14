package dev.sebesta.dastlauncher.feature.widgets

import android.content.ComponentName
import android.os.Process
import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.testing.assertHasRole
import dev.sebesta.dastlauncher.core.testing.assertMinTouchTargetHeight
import dev.sebesta.dastlauncher.data.widgets.WidgetProfileKind
import dev.sebesta.dastlauncher.feature.widgets.bind.ProviderSelection
import dev.sebesta.dastlauncher.feature.widgets.picker.WidgetPreview
import dev.sebesta.dastlauncher.feature.widgets.picker.WidgetProviderGroup
import dev.sebesta.dastlauncher.feature.widgets.picker.WidgetProviderItem
import dev.sebesta.dastlauncher.feature.widgets.picker.WidgetSizeHint
import dev.sebesta.dastlauncher.feature.widgets.ui.WidgetPickerContent
import dev.sebesta.dastlauncher.feature.widgets.ui.WidgetPickerTestTags
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w360dp-h720dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class WidgetPickerUiTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun `app row expands and the widget row selects the provider`() {
        val clock = item("com.alza", "Alza clock")
        val selected = mutableListOf<ProviderSelection>()
        var state by mutableStateOf(
            WidgetPickerState(groups = listOf(group("Alza", "com.alza", listOf(clock)))),
        )
        compose.setContent {
            DastLauncherTheme {
                WidgetPickerContent(
                    state = state,
                    onQueryChange = {},
                    onToggleGroup = { key ->
                        state = state.copy(expandedGroupKey = if (state.expandedGroupKey == key) null else key)
                    },
                    loadPreview = { WidgetPreview.None },
                    onSelect = { selected += it },
                )
            }
        }

        compose.onNodeWithText("Alza")
            .assertHasRole(Role.Button)
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Collapsed"))
            .assertMinTouchTargetHeight()
        compose.onNodeWithText("1 widget").assertIsDisplayed()
        compose.onAllNodesWithText("Alza clock").assertCountEquals(0)

        compose.onNodeWithText("Alza").performClick()
        compose.onNodeWithText("Alza")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Expanded"))
        compose.onNodeWithText("Alza clock").assertIsDisplayed().assertMinTouchTargetHeight().performClick()
        assertEquals(listOf(clock.selection), selected)
    }

    @Test
    fun `search hides the letter rail and keeps matching rows`() {
        compose.setContent {
            DastLauncherTheme {
                WidgetPickerContent(
                    state = WidgetPickerState(
                        query = "Browser",
                        groups = listOf(
                            group("Browser", "com.browser", listOf(item("com.browser", "Tabs"))),
                        ),
                    ),
                    onQueryChange = {},
                    onToggleGroup = {},
                    loadPreview = { WidgetPreview.None },
                    onSelect = {},
                )
            }
        }
        compose.onAllNodesWithTag(WidgetPickerTestTags.RAIL).assertCountEquals(0)
        compose.onAllNodesWithText("Suggestions").assertCountEquals(0)
        compose.onNodeWithText("Tabs").assertIsDisplayed()
        compose.onAllNodesWithText("Alza clock").assertCountEquals(0)
    }

    @Test
    fun `rail setProgress jumps toward a later letter section`() {
        compose.setContent {
            DastLauncherTheme {
                WidgetPickerContent(
                    state = WidgetPickerState(
                        groups = listOf(
                            group("Alza", "com.alza", listOf(item("com.alza", "Alza clock"))),
                            group("Browser", "com.browser", listOf(item("com.browser", "Tabs"))),
                            group("Calendar", "com.calendar", listOf(item("com.calendar", "Agenda"))),
                        ),
                    ),
                    onQueryChange = {},
                    onToggleGroup = {},
                    loadPreview = { WidgetPreview.None },
                    onSelect = {},
                )
            }
        }
        compose.onNodeWithText("Suggestions").assertIsDisplayed()
        compose.onNodeWithTag(WidgetPickerTestTags.RAIL).assertIsDisplayed()
            .performSemanticsAction(SemanticsActions.SetProgress) { progress ->
                progress(3f)
            }
        compose.onNodeWithText("C").assertIsDisplayed()
        compose.onAllNodesWithText("Calendar").assertCountEquals(2)
    }

    @Test
    fun `each provider row can show a preview once the app is expanded`() {
        var loads = 0
        var state by mutableStateOf(
            WidgetPickerState(
                groups = listOf(
                    group(
                        "Alza",
                        "com.alza",
                        listOf(item("com.alza", "Alza clock"), item("com.alza", "Alza weather")),
                    ),
                ),
            ),
        )
        compose.setContent {
            DastLauncherTheme {
                WidgetPickerContent(
                    state = state,
                    onQueryChange = {},
                    onToggleGroup = { key ->
                        state = state.copy(expandedGroupKey = if (state.expandedGroupKey == key) null else key)
                    },
                    loadPreview = {
                        loads++
                        WidgetPreview.None
                    },
                    onSelect = {},
                )
            }
        }
        compose.waitForIdle()
        assertEquals(0, loads)
        compose.onNodeWithText("2 widgets").assertIsDisplayed()
        compose.onNodeWithText("Alza").performClick()
        compose.onNodeWithText("Alza clock").assertIsDisplayed()
        compose.onNodeWithText("Alza weather").assertIsDisplayed()
        compose.waitForIdle()
        assertTrue(loads >= 2)
    }

    private fun group(
        appLabel: String,
        packageName: String,
        providers: List<WidgetProviderItem>,
    ) = WidgetProviderGroup(
        appLabel = appLabel,
        packageName = packageName,
        profile = Process.myUserHandle(),
        profileKind = WidgetProfileKind.Personal,
        providers = providers,
    )

    private fun item(packageName: String, label: String): WidgetProviderItem {
        val info = providerInfo(ComponentName(packageName, "$packageName.Widget${label.hashCode()}"))
        return WidgetProviderItem(
            selection = ProviderSelection(
                info = info,
                profile = Process.myUserHandle(),
                label = label,
                heightDp = 120,
            ),
            sizeHint = WidgetSizeHint.Cells(2, 1),
        )
    }
}
