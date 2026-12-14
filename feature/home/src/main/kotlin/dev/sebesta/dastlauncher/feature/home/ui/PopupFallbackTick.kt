package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import dev.sebesta.dastlauncher.feature.home.rail.TickStrength

/**
 * One light tick each time [fallbacks] rises: the row swipe found nothing for the Row popup and the App sheet opened
 * in its place, so the hand feels the swipe was answered differently. A value already seen when home is composed
 * again does not tick.
 */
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
