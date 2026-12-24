package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.R
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp-xhdpi")
class MaterialComponentsTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun floatingToolbarIsOneNamedGroupAroundItsActions() {
        var clicks = 0
        composeRule.setContent {
            DastLauncherTheme {
                DastFloatingToolbar(expanded = true, contentDescription = "App actions") {
                    IconButton(onClick = { clicks++ }) {
                        Icon(
                            painter = painterResource(R.drawable.designsystem_ic_work),
                            contentDescription = "Work profile",
                        )
                    }
                }
            }
        }

        composeRule.onNodeWithContentDescription("App actions").assertExists()
        composeRule.onNodeWithContentDescription("Work profile").performClick()
        assertEquals(1, clicks)
    }

    @Test
    fun splitButtonMenuHalfReportsExpandedStateNotOnOff() {
        var expanded by mutableStateOf(false)
        var opened = 0
        composeRule.setContent {
            DastLauncherTheme {
                DastSplitButton(
                    label = "Open",
                    onClick = { opened++ },
                    menuExpanded = expanded,
                    onMenuExpandedChange = { expanded = it },
                    menuContentDescription = "More ways to open",
                )
            }
        }

        val menuHalf = composeRule.onNodeWithContentDescription("More ways to open")
        assertEquals(
            "Collapsed",
            menuHalf.fetchSemanticsNode().config[SemanticsProperties.StateDescription],
        )
        menuHalf.performClick()
        assertEquals(
            "Expanded",
            composeRule.onNodeWithContentDescription("More ways to open")
                .fetchSemanticsNode().config[SemanticsProperties.StateDescription],
        )
        composeRule.onNodeWithText("Open").performClick()
        assertEquals(1, opened)
    }

    @Test
    fun toggleButtonCarriesItsCheckedStateAndToggles() {
        var checked by mutableStateOf(true)
        composeRule.setContent {
            DastLauncherTheme {
                DastToggleButton(
                    checked = checked,
                    onCheckedChange = { checked = it },
                    label = "Work only",
                )
            }
        }

        composeRule.onNodeWithText("Work only").assertIsOn()
        composeRule.onNodeWithText("Work only").performClick()
        composeRule.onNodeWithText("Work only").assertIsOff()
    }

    @Test
    fun searchBarFieldIsNamedByItsPlaceholderAndTakesText() {
        composeRule.setContent {
            DastLauncherTheme {
                DastSearchBar(
                    textFieldState = rememberTextFieldState(),
                    placeholder = "Search settings",
                ) {
                    Text(text = "Results")
                }
            }
        }

        composeRule.onAllNodes(hasText("Search settings") and hasSetTextAction()).onFirst().performClick()
        composeRule.onAllNodes(
            hasText("Search settings") and hasSetTextAction(),
        ).onFirst().performTextInput("wallpaper")
        composeRule.onAllNodes(hasText("wallpaper")).onFirst().assertExists()
    }

    @Test
    fun pullToRefreshAnnouncesRefreshingUnderReducedMotion() {
        composeRule.setContent {
            DastLauncherTheme(reducedMotion = true) {
                DastPullToRefreshBox(isRefreshing = true, onRefresh = {}) {
                    LazyColumn {
                        item { Text(text = "Apps") }
                    }
                }
            }
        }

        composeRule.onNodeWithContentDescription("Refreshing").assertIsDisplayed()
    }

    @Test
    fun datePickerConfirmWaitsForASelection() {
        var confirmed: Long? = null
        composeRule.setContent {
            DastLauncherTheme {
                DastDatePickerDialog(
                    initialSelectedDateMillis = null,
                    onDismissRequest = {},
                    onConfirm = { confirmed = it },
                    confirmLabel = "Set date",
                    dismissLabel = "Cancel",
                )
            }
        }

        composeRule.onNodeWithText("Set date").assertIsNotEnabled()
        assertEquals(null, confirmed)
    }

    @Test
    fun timePickerConfirmHandsBackTheShownTime() {
        var confirmed: Pair<Int, Int>? = null
        composeRule.setContent {
            DastLauncherTheme {
                DastTimePickerDialog(
                    initialHour = 7,
                    initialMinute = 30,
                    onDismissRequest = {},
                    onConfirm = { hour, minute -> confirmed = hour to minute },
                    confirmLabel = "Set time",
                    dismissLabel = "Cancel",
                    is24Hour = true,
                )
            }
        }

        composeRule.onNodeWithText("Set time").assertIsEnabled().performClick()
        assertEquals(7 to 30, confirmed)
    }

    @Test
    fun tooltipTextAppearsOnLongPressAndAnchorKeepsItsName() {
        composeRule.setContent {
            DastLauncherTheme {
                DastTooltip(text = "Work profile: apps and data stay separate") {
                    IconButton(onClick = {}) {
                        Icon(
                            painter = painterResource(R.drawable.designsystem_ic_work),
                            contentDescription = "Work profile",
                        )
                    }
                }
            }
        }

        composeRule.onNodeWithContentDescription("Work profile").performTouchInput { longClick() }
        composeRule.onNodeWithText("Work profile: apps and data stay separate").assertIsDisplayed()
    }

    @Test
    fun snackbarHostShowsMessageAndAction() {
        composeRule.setContent {
            DastLauncherTheme {
                val hostState = remember { SnackbarHostState() }
                LaunchedEffect(hostState) {
                    hostState.showSnackbar(message = "App hidden", actionLabel = "Undo")
                }
                Box(Modifier.fillMaxSize()) {
                    DastSnackbarHost(hostState = hostState)
                }
            }
        }

        composeRule.onNodeWithText("App hidden").assertIsDisplayed()
        composeRule.onNodeWithText("Undo").assertIsDisplayed()
    }

    @Test
    fun emptySnackbarHostTakesNoRoom() {
        composeRule.setContent {
            DastLauncherTheme {
                DastSnackbarHost(hostState = remember { SnackbarHostState() }, modifier = Modifier.testTag("host"))
            }
        }

        composeRule.onNodeWithTag("host").assertHeightIsEqualTo(0.dp)
    }
}
