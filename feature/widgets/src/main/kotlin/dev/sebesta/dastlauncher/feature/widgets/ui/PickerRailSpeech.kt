package dev.sebesta.dastlauncher.feature.widgets.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import dev.sebesta.dastlauncher.core.model.AppSection
import dev.sebesta.dastlauncher.core.ui.rail.RailSpeech
import dev.sebesta.dastlauncher.feature.widgets.R
import dev.sebesta.dastlauncher.feature.widgets.picker.SUGGESTIONS_RAIL_LETTER

@Composable
internal fun pickerRailSpeech(letters: List<String>, shownIndex: Int, onJump: (Int) -> Unit): RailSpeech {
    val symbols = stringResource(R.string.widgets_picker_rail_symbols)
    val suggestions = stringResource(R.string.widgets_picker_suggestions)
    return RailSpeech(
        name = stringResource(R.string.widgets_picker_rail_name),
        state = stringResource(
            R.string.widgets_picker_rail_state,
            letterAnnouncement(letters[shownIndex], symbols, suggestions),
            shownIndex + 1,
            letters.size,
        ),
        actions = railJumpActions(letters, shownIndex, symbols, suggestions, onJump),
    )
}

private fun letterAnnouncement(
    letter: String,
    symbolsDescription: String,
    suggestionsDescription: String,
): String = when (letter) {
    AppSection.OTHER -> symbolsDescription
    SUGGESTIONS_RAIL_LETTER -> suggestionsDescription
    else -> letter
}

@Composable
private fun railJumpActions(
    letters: List<String>,
    selectedIndex: Int,
    symbolsDescription: String,
    suggestionsDescription: String,
    onJump: (Int) -> Unit,
): List<CustomAccessibilityAction> {
    val previous = stringResource(R.string.widgets_picker_rail_action_previous)
    val next = stringResource(R.string.widgets_picker_rail_action_next)
    val first = stringResource(R.string.widgets_picker_rail_action_first)
    val last = stringResource(R.string.widgets_picker_rail_action_last)
    return buildList {
        if (selectedIndex > 0) {
            add(
                CustomAccessibilityAction(previous) {
                    onJump(selectedIndex - 1)
                    true
                },
            )
        }
        if (selectedIndex < letters.lastIndex) {
            add(
                CustomAccessibilityAction(next) {
                    onJump(selectedIndex + 1)
                    true
                },
            )
        }
        add(
            CustomAccessibilityAction(first) {
                onJump(0)
                true
            },
        )
        add(
            CustomAccessibilityAction(last) {
                onJump(letters.lastIndex)
                true
            },
        )
        letters.forEachIndexed { index, letter ->
            add(
                CustomAccessibilityAction(
                    letterAnnouncement(letter, symbolsDescription, suggestionsDescription),
                ) {
                    onJump(index)
                    true
                },
            )
        }
    }
}
