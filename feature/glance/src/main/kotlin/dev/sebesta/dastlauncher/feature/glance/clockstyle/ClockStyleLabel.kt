package dev.sebesta.dastlauncher.feature.glance.clockstyle

import androidx.annotation.StringRes
import dev.sebesta.dastlauncher.feature.glance.GlanceClockStyle
import dev.sebesta.dastlauncher.feature.glance.R

/** The name TalkBack, the glance picker and the settings row give each clock style. */
@StringRes
fun GlanceClockStyle.labelRes(): Int = when (this) {
    GlanceClockStyle.Default -> R.string.glance_menu_clock_style_default
    GlanceClockStyle.Compact -> R.string.glance_clock_style_compact
    GlanceClockStyle.BoldTwoLine -> R.string.glance_menu_clock_style_bold
    GlanceClockStyle.TonalTwoLine -> R.string.glance_clock_style_tonal_two_line
    GlanceClockStyle.WeightContrast -> R.string.glance_clock_style_weight_contrast
    GlanceClockStyle.SpacedThin -> R.string.glance_clock_style_spaced_thin
    GlanceClockStyle.SpelledOut -> R.string.glance_clock_style_spelled_out
    GlanceClockStyle.Divider -> R.string.glance_clock_style_divider
    GlanceClockStyle.DotMatrix -> R.string.glance_clock_style_dot_matrix
}
