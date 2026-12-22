package dev.sebesta.dastlauncher.feature.home.ui

import android.os.Build
import android.view.HapticFeedbackConstants
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalView
import dev.sebesta.dastlauncher.core.designsystem.haptics.DastHaptic
import dev.sebesta.dastlauncher.core.designsystem.haptics.rememberDastHaptics
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.feature.home.rail.TickStrength

internal fun interface RailHaptics {
    fun tick(strength: TickStrength)

    fun hop() = Unit
}

@Composable
internal fun rememberRailHaptics(): RailHaptics {
    val view = LocalView.current
    val enabled = DastTheme.hapticsEnabled
    val dastHaptics = rememberDastHaptics()
    return remember(view, enabled, dastHaptics) {
        object : RailHaptics {
            override fun tick(strength: TickStrength) {
                if (enabled) view.performHapticFeedback(constantFor(strength))
            }

            override fun hop() = dastHaptics.perform(DastHaptic.Snap)
        }
    }
}

private fun constantFor(strength: TickStrength): Int = when {
    Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE -> when (strength) {
        TickStrength.Letter -> HapticFeedbackConstants.SEGMENT_FREQUENT_TICK
        TickStrength.Boundary -> HapticFeedbackConstants.SEGMENT_TICK
    }

    else -> when (strength) {
        TickStrength.Letter -> HapticFeedbackConstants.CLOCK_TICK
        TickStrength.Boundary -> HapticFeedbackConstants.CONTEXT_CLICK
    }
}
