package dev.sebesta.dastlauncher.feature.search

import android.view.View
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.Density
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.search.Availability
import dev.sebesta.dastlauncher.data.search.SearchSource
import dev.sebesta.dastlauncher.feature.search.model.FieldPosition
import dev.sebesta.dastlauncher.feature.search.model.SearchBlock
import dev.sebesta.dastlauncher.feature.search.model.SearchRow
import dev.sebesta.dastlauncher.feature.search.preview.SearchPreviewData
import dev.sebesta.dastlauncher.feature.search.preview.SearchPreviewTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h640dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
internal class SearchWindowInsetsTest {
    @get:Rule
    val composeRule = createComposeRule()

    private var hostView: View? = null

    @Test
    fun firstResultStartsBelowStatusBarAndFieldStaysAboveImeWhenParentConsumesSafeDrawing() {
        val state = longResults(FieldPosition.Bottom)
        showWithConsumingParent(state = state, imeVisible = true)
        dispatchSystemInsets(statusTop = 64, navBottom = 32, imeBottom = 420)

        val rootBounds = composeRule.onNodeWithTag(ROOT_TAG).fetchSemanticsNode().boundsInRoot
        val fieldBounds = composeRule.onNode(hasSetTextAction()).fetchSemanticsNode().boundsInRoot
        val listBounds = composeRule.onNode(verticalListMatcher).fetchSemanticsNode().boundsInRoot

        assertTrue(
            "Expected results list top (${listBounds.top}) below status bar (64px)",
            listBounds.top >= 64f,
        )
        assertTrue(
            "Expected field bottom (${fieldBounds.bottom}) above IME (${rootBounds.bottom - 420f})",
            fieldBounds.bottom <= rootBounds.bottom - 420f + 1f &&
                fieldBounds.bottom >= rootBounds.bottom - 420f - 32f,
        )

        // Typing keeps the field above the keyboard.
        composeRule.onNode(hasSetTextAction()).performTextInput("x")
        composeRule.waitForIdle()
        val afterTypingBounds = composeRule.onNode(hasSetTextAction()).fetchSemanticsNode().boundsInRoot
        assertTrue(
            "Expected field bottom after typing (${afterTypingBounds.bottom}) above IME (${rootBounds.bottom - 420f})",
            afterTypingBounds.bottom <= rootBounds.bottom - 420f + 1f,
        )
    }

    @Test
    fun threeButtonNavigationAnd200PercentFontScaleKeepFirstItemBelowStatusBarAndFieldAboveIme() {
        val state = longResults(FieldPosition.Bottom)
        showWithConsumingParent(state = state, imeVisible = true, fontScale = 2f)
        dispatchSystemInsets(statusTop = 72, navBottom = 96, imeBottom = 420)

        val rootBounds = composeRule.onNodeWithTag(ROOT_TAG).fetchSemanticsNode().boundsInRoot
        val fieldBounds = composeRule.onNode(hasSetTextAction()).fetchSemanticsNode().boundsInRoot
        val listBounds = composeRule.onNode(verticalListMatcher).fetchSemanticsNode().boundsInRoot

        assertTrue(listBounds.top >= 72f)
        assertTrue(fieldBounds.bottom <= rootBounds.bottom - 420f + 1f)
    }

    @Test
    fun withKeyboardClosedFieldClearsBothGestureAndThreeButtonNavigationBars() {
        showWithConsumingParent(state = SearchPreviewData.results, imeVisible = false)

        // Gesture nav
        dispatchSystemInsets(statusTop = 64, navBottom = 36, imeBottom = 0)
        val rootBounds = composeRule.onNodeWithTag(ROOT_TAG).fetchSemanticsNode().boundsInRoot
        val gestureFieldBounds = composeRule.onNode(hasSetTextAction()).fetchSemanticsNode().boundsInRoot
        assertTrue(gestureFieldBounds.bottom <= rootBounds.bottom - 36f + 1f)

        // 3-button nav
        dispatchSystemInsets(statusTop = 64, navBottom = 112, imeBottom = 0)
        val buttonFieldBounds = composeRule.onNode(hasSetTextAction()).fetchSemanticsNode().boundsInRoot
        assertTrue(buttonFieldBounds.bottom <= rootBounds.bottom - 112f + 1f)
    }

    @Test
    fun fieldAtTopStaysBelowStatusBarAndResultsStayAboveIme() {
        val state = longResults(FieldPosition.Top)
        showWithConsumingParent(state = state, imeVisible = true)
        dispatchSystemInsets(statusTop = 68, navBottom = 96, imeBottom = 400)

        val rootBounds = composeRule.onNodeWithTag(ROOT_TAG).fetchSemanticsNode().boundsInRoot
        val fieldBounds = composeRule.onNode(hasSetTextAction()).fetchSemanticsNode().boundsInRoot
        val firstResultBounds = composeRule.onNodeWithText("Item 1").fetchSemanticsNode().boundsInRoot

        assertTrue("Expected top field (${fieldBounds.top}) below status bar (68px)", fieldBounds.top >= 68f)
        assertTrue("Expected first result below top field", firstResultBounds.top >= fieldBounds.bottom)
        assertTrue(
            "Expected first result above IME",
            firstResultBounds.bottom <= rootBounds.bottom - 400f + 1f,
        )
    }

    @Test
    fun landscapeSideNavigationBarAndCutoutKeepFieldHorizontallyInset() {
        showWithConsumingParent(state = SearchPreviewData.results, imeVisible = false)
        dispatchSystemInsets(statusTop = 48, navLeft = 40, navRight = 96, navBottom = 0, imeBottom = 0)

        val rootBounds = composeRule.onNodeWithTag(ROOT_TAG).fetchSemanticsNode().boundsInRoot
        val fieldBounds = composeRule.onNode(hasSetTextAction()).fetchSemanticsNode().boundsInRoot

        assertTrue(fieldBounds.left >= 40f)
        assertTrue(fieldBounds.right <= rootBounds.right - 96f + 1f)
    }

    @Test
    fun scrollingResultsKeepsTheSearchFieldPinned() {
        val state = longResults(FieldPosition.Bottom)
        showWithConsumingParent(state = state, imeVisible = true)
        dispatchSystemInsets(statusTop = 64, navBottom = 48, imeBottom = 320)

        val beforeScroll = composeRule.onNode(hasSetTextAction()).fetchSemanticsNode().boundsInRoot
        composeRule.onNodeWithText("Item 1").performTouchInput { swipeUp() }
        composeRule.waitForIdle()
        val afterScroll = composeRule.onNode(hasSetTextAction()).fetchSemanticsNode().boundsInRoot

        assertEquals(beforeScroll, afterScroll)
    }

    private fun showWithConsumingParent(
        state: SearchUiState,
        imeVisible: Boolean,
        fontScale: Float = 1f,
    ) {
        composeRule.setContent {
            val view = LocalView.current
            SideEffect { hostView = view }
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = fontScale)) {
                SearchPreviewTheme {
                    // Simulate an ancestor consuming all safeDrawing insets via ModifierLocalConsumedWindowInsets
                    // without shrinking SearchScreen's bounds.
                    Box(
                        Modifier
                            .fillMaxSize()
                            .testTag(ROOT_TAG)
                            .consumeWindowInsets(WindowInsets.safeDrawing),
                    ) {
                        SearchScreen(
                            state = state,
                            onEvent = {},
                            modifier = Modifier.fillMaxSize(),
                            imeVisible = imeVisible,
                        )
                    }
                }
            }
        }
        composeRule.waitForIdle()
    }

    private fun dispatchSystemInsets(
        statusTop: Int = 0,
        navLeft: Int = 0,
        navRight: Int = 0,
        navBottom: Int = 0,
        imeBottom: Int = 0,
    ) {
        val insets = WindowInsetsCompat.Builder()
            .setInsets(WindowInsetsCompat.Type.statusBars(), Insets.of(0, statusTop, 0, 0))
            .setInsets(WindowInsetsCompat.Type.navigationBars(), Insets.of(navLeft, 0, navRight, navBottom))
            .setInsets(WindowInsetsCompat.Type.ime(), Insets.of(0, 0, 0, imeBottom))
            .build()
        composeRule.runOnUiThread {
            val view = requireNotNull(hostView)
            ViewCompat.dispatchApplyWindowInsets(view, insets)
        }
        composeRule.waitForIdle()
    }

    private fun longResults(fieldPosition: FieldPosition): SearchUiState {
        val rows = (1..25).map { index ->
            SearchRow.App(
                appId = AppEntryId("test.app.$index", "Main", 0L),
                label = "Item $index",
                profile = ProfileKind.Personal,
                availability = Availability.Available,
            )
        }
        return SearchUiState(
            text = "it",
            body = SearchBody.Results(listOf(SearchBlock.Rows(SearchSource.Apps, rows))),
            chips = listOf(SearchPreviewData.duckDuckGo),
            bestMatchKey = rows.first().key,
            filters = listOf(SearchSource.Apps),
            fieldPosition = fieldPosition,
        )
    }

    private companion object {
        const val ROOT_TAG = "insets_root"
        val verticalListMatcher = SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange)
    }
}
