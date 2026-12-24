package dev.sebesta.dastlauncher.feature.widgets.ui

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import dev.sebesta.dastlauncher.core.designsystem.component.Backdrop
import dev.sebesta.dastlauncher.core.designsystem.motion.ExpressiveMotion
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.model.AppSection
import dev.sebesta.dastlauncher.core.ui.rail.AlphabetRail
import dev.sebesta.dastlauncher.core.ui.rail.PxRect
import dev.sebesta.dastlauncher.core.ui.rail.RailController
import dev.sebesta.dastlauncher.core.ui.rail.RailEntry
import dev.sebesta.dastlauncher.core.ui.rail.RailLetterBubble
import dev.sebesta.dastlauncher.core.ui.rail.RailSetup
import dev.sebesta.dastlauncher.core.ui.rail.railScrub
import dev.sebesta.dastlauncher.core.ui.rail.rememberRailController
import dev.sebesta.dastlauncher.feature.widgets.picker.SUGGESTIONS_RAIL_LETTER
import dev.sebesta.dastlauncher.feature.widgets.picker.WidgetPickerListModel

@Composable
internal fun WidgetPickerRail(
    letters: List<String>,
    state: PickerRailState,
    setup: RailSetup,
    topInWindow: Int,
    modifier: Modifier = Modifier,
) {
    if (letters.isEmpty()) return
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        BoxWithConstraints(modifier.fillMaxSize()) {
            val width = constraints.maxWidth.toFloat()
            val entries = state.sections.entries
            val layout = remember(width, topInWindow, setup, entries) {
                setup.layout.inside(width, topInWindow.toFloat(), entries.size)
            }
            val controller = rememberRailController(entries, layout, setup.ticks)
            SideEffect {
                controller.listener = state
                state.controller = controller
            }
            ExpressiveMotion {
                AlphabetRail(
                    entries = entries,
                    layout = layout,
                    controller = controller,
                    committedEntry = state.shownEntry,
                    speech = pickerRailSpeech(letters, state.shownSection, state::jumpTo),
                    onJump = state::jumpToEntry,
                    stripModifier = Modifier.testTag(WidgetPickerTestTags.RAIL).railScrub(controller),
                    backdrop = Backdrop.Surface,
                )
                ChosenLetterBubble(entries, controller, layout.strip)
            }
        }
    }
}

@Composable
private fun ChosenLetterBubble(entries: List<RailEntry>, controller: RailController, strip: PxRect) {
    val entry = entries.getOrNull(controller.selectedEntry.intValue) ?: return
    RailLetterBubble(
        entry = entry,
        controller = controller,
        top = strip.top,
        bottom = strip.bottom,
        modifier = Modifier.testTag(WidgetPickerTestTags.RAIL_BUBBLE),
    )
}

@Preview
@Composable
private fun WidgetPickerRailPreview() {
    val setup = pickerPreviewRail()
    val letters = listOf(SUGGESTIONS_RAIL_LETTER, "A", "C", AppSection.OTHER)
    val model = WidgetPickerListModel(emptyList(), letters, letters.withIndex().associate { (at, it) -> it to at })
    DastLauncherTheme {
        WidgetPickerRail(
            letters = letters,
            state = rememberPickerRailState(model, rememberLazyListState(), setup),
            setup = setup,
            topInWindow = 0,
        )
    }
}
