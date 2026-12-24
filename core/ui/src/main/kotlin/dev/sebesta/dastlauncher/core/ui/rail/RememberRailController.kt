package dev.sebesta.dastlauncher.core.ui.rail

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalDensity
import dev.sebesta.dastlauncher.core.designsystem.component.compactLetterBubbleDiameter
import dev.sebesta.dastlauncher.core.designsystem.motion.ExpressiveMotion
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme

@Composable
fun rememberRailController(entries: List<RailEntry>, layout: RailLayout, ticks: Boolean): RailController {
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val haptics = rememberRailHaptics()
    val config = remember(entries, layout, ticks) {
        RailConfig(
            geometry = layout.geometry,
            tickStrengths = entries.map { it.tickStrength },
            ticksEnabled = ticks,
            chooseEnabled = false,
            chooseEngageDistance = 0f,
            chooseDisengageDistance = 0f,
        )
    }
    val controller = remember(scope, haptics) { RailController(scope, haptics, layout, config) }
    controller.layout = layout
    controller.config = config
    controller.reducedMotion = DastTheme.reducedMotion
    controller.wave = rememberWaveShape()
    controller.bubble.path = remember(density) { bubblePath(density) }
    controller.fallbackBubbleDiameter = with(density) { compactLetterBubbleDiameter(density).toPx() }
    ExpressiveMotion {
        controller.motionSpec = MaterialTheme.motionScheme.fastSpatialSpec()
        controller.settleSpec = MaterialTheme.motionScheme.defaultSpatialSpec()
        controller.followSpec = MaterialTheme.motionScheme.fastEffectsSpec()
    }
    return controller
}
