package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.runtime.Composition
import androidx.compose.runtime.ExperimentalComposeRuntimeApi
import androidx.compose.runtime.RecomposeScope
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.currentComposer
import androidx.compose.runtime.tooling.CompositionObserver
import androidx.compose.runtime.tooling.ObservableComposition
import androidx.compose.runtime.tooling.setObserver
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.model.AppSection
import dev.sebesta.dastlauncher.feature.home.HomeScreen
import dev.sebesta.dastlauncher.feature.home.HomeUiState
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import dev.sebesta.dastlauncher.feature.home.data.toHomeSection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalComposeRuntimeApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w393dp-h852dp-420dpi")
class RowsStayStillWhileScrubbingTest {
    @get:Rule
    val compose = createComposeRule()

    private val letters = ('A'..'Z').map(Char::toString)
    private val counter = RowRecompositionCounter()

    private fun showHome() {
        compose.setContent {
            val root = currentComposer.composition
            SideEffect { counter.observe(root) }
            DastLauncherTheme {
                HomeScreen(
                    state = HomeUiState.Ready(
                        favouriteItems = PreviewData.favouriteItems,
                        sections = letters.map { letter ->
                            val rows = (1..ROWS_PER_LETTER).map { PreviewData.entry("$letter app $it", letter) }
                            AppSection(letter, rows).toHomeSection()
                        },
                    ),
                    onEvent = {},
                )
            }
        }
        compose.waitForIdle()
    }

    private fun letterOnRail(letter: String): Offset {
        val rail = compose.onNodeWithTag(HomeTestTags.RAIL).fetchSemanticsNode().boundsInRoot
        val pitch = rail.height / (letters.size + RAIL_EXTRA_ENTRIES)
        return Offset(rail.center.x, rail.top + pitch * (letters.indexOf(letter) + FIRST_LETTER_SLOT))
    }

    @Test
    fun movingTheFingerOverTheLettersRecomposesNoRowThroughTheScrubState() {
        showHome()
        compose.mainClock.autoAdvance = false
        compose.onRoot().performTouchInput { down(letterOnRail("B")) }
        frames(SETTLE_FRAMES)
        compose.onRoot().performTouchInput { moveTo(letterOnRail("C")) }
        frames(SETTLE_FRAMES)
        val rowsBefore = counter.rowsComposed
        counter.reset()

        letters.subList(letters.indexOf("D"), letters.indexOf("W")).forEach { letter ->
            counter.step++
            compose.onRoot().performTouchInput { moveTo(letterOnRail(letter)) }
            frames(SETTLE_FRAMES)
        }

        assertTrue("rows were composed before the scrub", rowsBefore >= MIN_ROWS_ON_SCREEN)
        assertEquals(
            "rows recomposed by a state change while the finger moved",
            emptyList<String>(),
            counter.rowRecompositions,
        )
    }

    private fun frames(count: Int) = repeat(count) { compose.mainClock.advanceTimeByFrame() }

    private class RowRecompositionCounter : CompositionObserver {
        private var current: ObservableComposition? = null
        private var root: Any? = null
        var step = 0
        private val compositionOf = HashMap<RecomposeScope, ObservableComposition>()
        private val readersOf = HashMap<Any, MutableSet<ObservableComposition>>()
        private val pendingCauses = HashMap<RecomposeScope, String>()
        private val recomposed = ArrayList<Pair<ObservableComposition, String>>()

        val rowsComposed: Int get() = itemCompositions().size

        val rowRecompositions: List<String>
            get() {
                val items = itemCompositions()
                return recomposed
                    .filter { (composition, cause) -> composition in items && ITEM_PROVIDER !in cause }
                    .map { it.second }
            }

        fun observe(composition: Composition) {
            if (root != null) return
            root = composition
            (composition as ObservableComposition).setObserver(this)
        }

        fun reset() {
            recomposed.clear()
            pendingCauses.clear()
        }

        private fun itemCompositions(): Set<ObservableComposition> = readersOf.entries
            .filter { (value, _) -> value.toString().contains(ITEM_PROVIDER) }
            .flatMap { it.value }
            .filterTo(HashSet()) { it !== root }

        override fun onBeginComposition(composition: ObservableComposition) {
            current = composition
        }

        override fun onEndComposition(composition: ObservableComposition) {
            current = null
        }

        override fun onScopeEnter(scope: RecomposeScope) {
            val composition = current ?: return
            if (compositionOf.putIfAbsent(scope, composition) == null) return
            pendingCauses.remove(scope)?.let { cause -> recomposed += composition to "step $step: $cause" }
        }

        override fun onReadInScope(scope: RecomposeScope, value: Any) {
            val composition = current ?: return
            readersOf.getOrPut(value) { HashSet() } += composition
        }

        override fun onScopeInvalidated(scope: RecomposeScope, value: Any?) {
            pendingCauses[scope] = value?.toString()?.take(CAUSE_LENGTH) ?: "unknown"
        }

        override fun onScopeDisposed(scope: RecomposeScope) {
            compositionOf.remove(scope)
            pendingCauses.remove(scope)
        }

        override fun onScopeExit(scope: RecomposeScope) = Unit
    }

    private companion object {
        const val ROWS_PER_LETTER = 3
        const val RAIL_EXTRA_ENTRIES = 3
        const val FIRST_LETTER_SLOT = 2
        const val SETTLE_FRAMES = 4
        const val CAUSE_LENGTH = 120
        const val ITEM_PROVIDER = "LazyListItemProvider"
        const val MIN_ROWS_ON_SCREEN = 8
    }
}
