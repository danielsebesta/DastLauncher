package dev.sebesta.dastlauncher.feature.widgets

import android.content.ComponentName
import android.os.Process
import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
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
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.model.RailLook
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.core.testing.assertHasRole
import dev.sebesta.dastlauncher.core.testing.assertMinTouchTargetHeight
import dev.sebesta.dastlauncher.core.ui.rail.RailSetup
import dev.sebesta.dastlauncher.data.widgets.WidgetProfileKind
import dev.sebesta.dastlauncher.feature.widgets.bind.ProviderSelection
import dev.sebesta.dastlauncher.feature.widgets.picker.WidgetPreview
import dev.sebesta.dastlauncher.feature.widgets.picker.WidgetProviderGroup
import dev.sebesta.dastlauncher.feature.widgets.picker.WidgetProviderItem
import dev.sebesta.dastlauncher.feature.widgets.picker.WidgetSizeHint
import dev.sebesta.dastlauncher.feature.widgets.ui.WidgetPickerContent
import dev.sebesta.dastlauncher.feature.widgets.ui.WidgetPickerTestTags
import dev.sebesta.dastlauncher.feature.widgets.ui.pickerPreviewRail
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
                    railSetup = pickerPreviewRail(),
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

    private lateinit var home: RailSetup

    private fun showAlphabet(
        thumbSide: ThumbSide = ThumbSide.Right,
        look: RailLook = RailLook(),
        contentTop: Int = 0,
    ) {
        compose.setContent {
            DastLauncherTheme {
                WidgetPickerContent(
                    state = WidgetPickerState(
                        groups = ('A'..'Z').map { letter ->
                            group("$letter app", "com.$letter", listOf(item("com.$letter", "$letter widget")))
                        },
                    ),
                    onQueryChange = {},
                    onToggleGroup = {},
                    loadPreview = { WidgetPreview.None },
                    onSelect = {},
                    railSetup = pickerPreviewRail(thumbSide, look).also { home = it },
                    topInWindow = contentTop,
                )
            }
        }
        compose.waitForIdle()
    }

    private fun railBounds() = compose.onNodeWithTag(WidgetPickerTestTags.RAIL).fetchSemanticsNode().boundsInRoot

    private fun bubble() = compose.onNodeWithTag(WidgetPickerTestTags.RAIL_BUBBLE, useUnmergedTree = true)

    @Test
    fun `scrubbing the rail moves the list, pulls the bubble ahead and keeps the letter`() {
        showAlphabet()
        val rail = railBounds()

        compose.onRoot().performTouchInput { down(Offset(rail.center.x, rail.center.y)) }
        compose.waitForIdle()
        val resting = bubble().fetchSemanticsNode().boundsInRoot
        compose.onRoot().performTouchInput { moveTo(Offset(rail.left - rail.width, rail.center.y)) }
        compose.waitForIdle()
        assertTrue(bubble().fetchSemanticsNode().boundsInRoot.right < resting.left)

        compose.onRoot().performTouchInput { up() }
        compose.waitForIdle()
        compose.onNodeWithText("A app").assertDoesNotExist()
    }

    @Test
    fun `a touch the system takes away puts the list back`() {
        showAlphabet()
        val rail = railBounds()

        compose.onRoot().performTouchInput { down(Offset(rail.center.x, rail.center.y)) }
        compose.waitForIdle()
        compose.onNodeWithText("A app").assertDoesNotExist()
        compose.onRoot().performTouchInput { cancel() }
        compose.waitForIdle()

        compose.onNodeWithText("A app").assertIsDisplayed()
    }

    @Test
    fun `the letters stand where they stand on Home, at rest and while scrubbing`() {
        showAlphabet(look = RailLook(letterSp = 14, spacingPercent = 60), contentTop = CONTENT_TOP)
        val top = home.layout.strip.top - CONTENT_TOP
        val atRest = railBounds()

        assertEquals(top, atRest.top, 1f)
        assertEquals(home.layout.geometry.pitch * (home.entries.size + 1), atRest.height, 1f)
        assertEquals(home.layout.strip.left, atRest.left, 1f)

        compose.onRoot().performTouchInput { down(atRest.center) }
        compose.onRoot().performTouchInput { moveTo(Offset(atRest.left - 80f, atRest.bottom - 20f)) }
        compose.waitForIdle()
        assertEquals(atRest, railBounds())
    }

    @Test
    fun `the rail stands on the side set for Home`() {
        showAlphabet(thumbSide = ThumbSide.Left)

        assertEquals(0f, railBounds().left, 1f)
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

    private companion object {
        const val CONTENT_TOP = 80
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
