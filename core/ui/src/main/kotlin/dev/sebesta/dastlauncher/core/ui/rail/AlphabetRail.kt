package dev.sebesta.dastlauncher.core.ui.rail

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.IntOffset
import dev.sebesta.dastlauncher.core.designsystem.component.Backdrop
import dev.sebesta.dastlauncher.core.designsystem.focus.focusRing
import dev.sebesta.dastlauncher.core.designsystem.focus.rememberFocusRingColors
import dev.sebesta.dastlauncher.core.ui.input.RailKeys
import kotlin.math.roundToInt

@Composable
fun AlphabetRail(
    entries: List<RailEntry>,
    layout: RailLayout,
    controller: RailController,
    committedEntry: Int,
    speech: RailSpeech,
    onJump: (Int) -> Unit,
    modifier: Modifier = Modifier,
    stripModifier: Modifier = Modifier,
    restVisibility: () -> Float = { 1f },
    backdrop: Backdrop = Backdrop.Wallpaper,
) {
    val density = LocalDensity.current
    val shown = if (controller.mirrored) layout.mirrored() else layout
    val strip = shown.strip

    Box(
        modifier = modifier
            .offset { IntOffset(strip.left.roundToInt(), strip.top.roundToInt()) }
            .size(with(density) { strip.width.toDp() }, with(density) { strip.height.toDp() })
            .then(stripModifier)
            .semantics {
                contentDescription = speech.name
                stateDescription = speech.state
                progressBarRangeInfo = ProgressBarRangeInfo(
                    current = committedEntry.toFloat(),
                    range = 0f..entries.lastIndex.toFloat().coerceAtLeast(0f),
                    steps = (entries.size - 2).coerceAtLeast(0),
                )
                setProgress { target ->
                    onJump(target.roundToInt().coerceIn(0, entries.lastIndex.coerceAtLeast(0)))
                    true
                }
                customActions = speech.actions
            }
            .onKeyEvent { event ->
                event.type == KeyEventType.KeyDown && keyJump(event.key, entries.lastIndex, committedEntry, onJump)
            }
            .focusRing(rememberFocusRingColors(onWallpaper = backdrop == Backdrop.Wallpaper))
            .focusable(),
    ) {
        RailLetters(entries, shown, controller, committedEntry, Modifier.fillMaxSize(), restVisibility, backdrop)
    }
}

private fun keyJump(key: Key, last: Int, current: Int, onJump: (Int) -> Unit): Boolean {
    val target = RailKeys.target(key, current, last) ?: return false
    onJump(target)
    return true
}
