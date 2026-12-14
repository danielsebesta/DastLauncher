package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.annotation.StringRes
import dev.sebesta.dastlauncher.feature.glance.GlanceClockStyle
import dev.sebesta.dastlauncher.feature.settings.R

/** The name of each clock style, which its row and the picker show. */
@StringRes
internal fun GlanceClockStyle.label(): Int = when (this) {
    GlanceClockStyle.Default -> R.string.settings_clock_style_default
    GlanceClockStyle.BoldTwoLine -> R.string.settings_clock_style_bold
}
