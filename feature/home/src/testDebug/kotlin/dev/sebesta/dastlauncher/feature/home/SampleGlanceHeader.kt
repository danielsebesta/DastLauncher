package dev.sebesta.dastlauncher.feature.home

import androidx.compose.runtime.Composable
import dev.sebesta.dastlauncher.feature.glance.GlanceHeader
import dev.sebesta.dastlauncher.feature.glance.GlanceUiState

/** The shortest header home has: a one-line clock and the date. */
@Composable
internal fun SampleGlanceHeader() {
    GlanceHeader(GlanceUiState(clock = "14:30", date = "Sat 12 Dec"), onEvent = {})
}
