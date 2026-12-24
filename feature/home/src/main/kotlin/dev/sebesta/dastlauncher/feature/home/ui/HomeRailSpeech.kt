package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import dev.sebesta.dastlauncher.core.ui.rail.RailEntry
import dev.sebesta.dastlauncher.core.ui.rail.RailEntryKind
import dev.sebesta.dastlauncher.core.ui.rail.RailSpeech
import dev.sebesta.dastlauncher.feature.home.R

@Composable
internal fun homeRailSpeech(entries: List<RailEntry>, committedEntry: Int, onJump: (Int) -> Unit): RailSpeech {
    val name = stringResource(R.string.home_rail_name)
    val label = entries.getOrNull(committedEntry)?.let { entryName(it) }.orEmpty()
    val state = stringResource(R.string.home_rail_state, label, committedEntry + 1, entries.size)
    val actions = railActions(entries.lastIndex, committedEntry, onJump)
    return remember(name, state, actions) { RailSpeech(name, state, actions) }
}

@Composable
internal fun entryName(entry: RailEntry): String = when (entry.kind) {
    RailEntryKind.Favourites -> stringResource(R.string.home_rail_favourites)
    RailEntryKind.Symbols -> stringResource(R.string.home_rail_symbols)
    RailEntryKind.Settings -> stringResource(R.string.home_rail_settings)
    RailEntryKind.Section -> entry.label
}

@Composable
private fun railActions(last: Int, current: Int, onJump: (Int) -> Unit): List<CustomAccessibilityAction> {
    val previous = stringResource(R.string.home_rail_action_previous)
    val next = stringResource(R.string.home_rail_action_next)
    val first = stringResource(R.string.home_rail_action_first)
    val final = stringResource(R.string.home_rail_action_last)
    val home = stringResource(R.string.home_rail_action_home)
    return remember(previous, next, first, final, home, last, current, onJump) {
        listOf(
            CustomAccessibilityAction(previous) {
                onJump((current - 1).coerceAtLeast(0))
                true
            },
            CustomAccessibilityAction(next) {
                onJump((current + 1).coerceAtMost(last))
                true
            },
            CustomAccessibilityAction(first) {
                onJump(1.coerceAtMost(last))
                true
            },
            CustomAccessibilityAction(final) {
                onJump(last)
                true
            },
            CustomAccessibilityAction(home) {
                onJump(0)
                true
            },
        )
    }
}
