package dev.sebesta.dastlauncher.feature.widgets.ui

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import dev.sebesta.dastlauncher.core.designsystem.component.Backdrop
import dev.sebesta.dastlauncher.core.designsystem.motion.ExpressiveMotion
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.model.AppSection
import dev.sebesta.dastlauncher.core.ui.rail.AlphabetRail
import dev.sebesta.dastlauncher.core.ui.rail.RailController
import dev.sebesta.dastlauncher.core.ui.rail.RailEntry
import dev.sebesta.dastlauncher.core.ui.rail.RailEntryKind
import dev.sebesta.dastlauncher.core.ui.rail.RailLayout
import dev.sebesta.dastlauncher.core.ui.rail.RailLetterBubble
import dev.sebesta.dastlauncher.core.ui.rail.RailRoom
import dev.sebesta.dastlauncher.core.ui.rail.RailSetup
import dev.sebesta.dastlauncher.core.ui.rail.RailTokens
import dev.sebesta.dastlauncher.core.ui.rail.extraTouchWidth
import dev.sebesta.dastlauncher.core.ui.rail.railGlyphHeight
import dev.sebesta.dastlauncher.core.ui.rail.railScrub
import dev.sebesta.dastlauncher.core.ui.rail.rememberRailController
import dev.sebesta.dastlauncher.feature.widgets.picker.SUGGESTIONS_RAIL_LETTER

@Composable
internal fun WidgetPickerRail(
    letters: List<String>,
    state: PickerRailState,
    setup: RailSetup,
    modifier: Modifier = Modifier,
) {
    if (letters.isEmpty()) return
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        BoxWithConstraints(modifier.fillMaxSize()) {
            val density = LocalDensity.current
            val width = constraints.maxWidth.toFloat()
            val bottom = (constraints.maxHeight - WindowInsets.navigationBars.getBottom(density)).toFloat()
            val entries = remember(letters) { letters.map(::pickerRailEntry) }
            val layout = remember(width, bottom, letters.size, setup, density) {
                density.pickerRailLayout(width, bottom, letters.size, setup)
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
                    committedEntry = state.shownSection,
                    speech = pickerRailSpeech(letters, state.shownSection, state::jumpTo),
                    onJump = state::jumpTo,
                    stripModifier = Modifier.testTag(WidgetPickerTestTags.RAIL).railScrub(controller),
                    backdrop = Backdrop.Surface,
                )
                ChosenLetterBubble(entries, controller, bottom)
            }
        }
    }
}

@Composable
private fun ChosenLetterBubble(entries: List<RailEntry>, controller: RailController, bottom: Float) {
    val entry = entries.getOrNull(controller.selectedEntry.intValue) ?: return
    RailLetterBubble(
        entry = entry,
        controller = controller,
        top = 0f,
        bottom = bottom,
        modifier = Modifier.testTag(WidgetPickerTestTags.RAIL_BUBBLE),
    )
}

private fun pickerRailEntry(letter: String): RailEntry {
    val isLetter = letter != SUGGESTIONS_RAIL_LETTER && letter != AppSection.OTHER
    return RailEntry(letter, letter, if (isLetter) RailEntryKind.Section else RailEntryKind.Symbols)
}

private fun Density.pickerRailLayout(width: Float, bottom: Float, count: Int, setup: RailSetup) =
    RailLayout.compute(
        windowWidth = width,
        railTop = 0f,
        columnBottom = bottom,
        entryCount = count,
        stripWidth = (Sizes.MinTouchTarget + setup.size.extraTouchWidth).toPx(),
        minPitch = RailTokens.MinPitch.toPx(),
        maxPitch = (if (setup.followsFinger) RailTokens.CompactMaxPitch else RailTokens.MaxPitch).toPx(),
        thumbSide = setup.thumbSide,
        glyphHeight = railGlyphHeight(size = setup.size),
        topLimit = 0f,
        room = if (setup.followsFinger) RailRoom(0f, bottom, RailTokens.ScrubPitch.toPx()) else null,
        size = setup.size,
    )

@Preview
@Composable
private fun WidgetPickerRailPreview() {
    val letters = listOf(SUGGESTIONS_RAIL_LETTER, "A", "B", "C", AppSection.OTHER)
    DastLauncherTheme {
        WidgetPickerRail(
            letters = letters,
            state = rememberPickerRailState(rememberLazyListState(), letters.indices.toList()),
            setup = RailSetup(),
        )
    }
}
