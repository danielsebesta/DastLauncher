package dev.sebesta.dastlauncher.feature.glance.clock

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.glance.GlanceClockStyle
import dev.sebesta.dastlauncher.feature.glance.preview.GlancePreviewTheme
import dev.sebesta.dastlauncher.feature.glance.preview.PreviewGlanceConditions

/** Every clock style, so each one has a preview in the four conditions. */
private class ClockStyleProvider : PreviewParameterProvider<GlanceClockStyle> {
    override val values: Sequence<GlanceClockStyle> = GlanceClockStyle.entries.asSequence()
}

@PreviewGlanceConditions
@Composable
private fun ClockFaceHeaderPreview(@PreviewParameter(ClockStyleProvider::class) style: GlanceClockStyle) {
    GlancePreviewTheme {
        ClockFace(
            style = style,
            clock = "14:30",
            ink = wallpaperInk(),
            size = ClockSize.Header,
            modifier = Modifier.padding(Spacing.Large),
        )
    }
}

@PreviewGlanceConditions
@Composable
private fun ClockFaceTwelveHourPreview(@PreviewParameter(ClockStyleProvider::class) style: GlanceClockStyle) {
    GlancePreviewTheme {
        ClockFace(
            style = style,
            clock = "8:50 PM",
            ink = wallpaperInk(),
            size = ClockSize.Header,
            modifier = Modifier.padding(Spacing.Large),
        )
    }
}
