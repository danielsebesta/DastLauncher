package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import dev.sebesta.dastlauncher.core.ui.rail.TickStrength
import dev.sebesta.dastlauncher.core.ui.rail.rememberRailHaptics

@Composable
internal fun PopupFallbackTick(fallbacks: Int) {
    val haptics = rememberRailHaptics()
    var seen by remember { mutableIntStateOf(fallbacks) }
    LaunchedEffect(fallbacks) {
        if (fallbacks != seen) {
            seen = fallbacks
            haptics.tick(TickStrength.Letter)
        }
    }
}
