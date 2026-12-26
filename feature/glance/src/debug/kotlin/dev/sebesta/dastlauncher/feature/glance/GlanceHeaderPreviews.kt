package dev.sebesta.dastlauncher.feature.glance

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.glance.preview.GlancePreviewData
import dev.sebesta.dastlauncher.feature.glance.preview.GlancePreviewTheme
import dev.sebesta.dastlauncher.feature.glance.preview.GlancePreviewWallpaper
import dev.sebesta.dastlauncher.feature.glance.preview.PreviewGlanceConditions

@PreviewGlanceConditions
@Composable
private fun GlanceHeaderPreview() {
    GlancePreviewTheme {
        GlanceHeader(state = GlancePreviewData.alarm, onEvent = {}, modifier = Modifier.padding(Spacing.Large))
    }
}

@PreviewGlanceConditions
@Composable
private fun GlanceHeaderChargingPreview() {
    GlancePreviewTheme {
        GlanceHeader(state = GlancePreviewData.charging, onEvent = {}, modifier = Modifier.padding(Spacing.Large))
    }
}

@PreviewGlanceConditions
@Composable
private fun GlanceHeaderWithDoNotDisturbPreview() {
    GlancePreviewTheme {
        GlanceHeader(state = GlancePreviewData.doNotDisturb, onEvent = {}, modifier = Modifier.padding(Spacing.Large))
    }
}

@PreviewGlanceConditions
@Composable
private fun GlanceHeaderWithoutSlotPreview() {
    GlancePreviewTheme {
        GlanceHeader(state = GlancePreviewData.idle, onEvent = {}, modifier = Modifier.padding(Spacing.Large))
    }
}

@PreviewGlanceConditions
@Composable
private fun GlanceHeaderWithWeatherPreview() {
    GlancePreviewTheme {
        GlanceHeader(state = GlancePreviewData.weather, onEvent = {}, modifier = Modifier.padding(Spacing.Large))
    }
}

@PreviewGlanceConditions
@Composable
private fun GlanceHeaderWithNextEventPreview() {
    GlancePreviewTheme {
        GlanceHeader(state = GlancePreviewData.nextEvent, onEvent = {}, modifier = Modifier.padding(Spacing.Large))
    }
}

@PreviewGlanceConditions
@Composable
private fun GlanceHeaderWithCalendarPromptPreview() {
    GlancePreviewTheme {
        GlanceHeader(
            state = GlancePreviewData.calendarPrompt,
            onEvent = {},
            modifier = Modifier.padding(Spacing.Large),
        )
    }
}

@PreviewGlanceConditions
@Composable
private fun GlanceHeaderWithMediaShownPreview() {
    GlancePreviewTheme {
        GlanceHeader(state = GlancePreviewData.mediaShown, onEvent = {}, modifier = Modifier.padding(Spacing.Large))
    }
}

@PreviewGlanceConditions
@Composable
private fun GlanceHeaderWithMediaHiddenPreview() {
    GlancePreviewTheme {
        GlanceHeader(state = GlancePreviewData.mediaHidden, onEvent = {}, modifier = Modifier.padding(Spacing.Large))
    }
}

@Preview
@Composable
private fun GlanceHeaderOnABusyWallpaperPreview() {
    GlancePreviewTheme(wallpaper = GlancePreviewWallpaper.Busy, darkTheme = false) {
        GlanceHeader(state = GlancePreviewData.lowBattery, onEvent = {}, modifier = Modifier.padding(Spacing.Large))
    }
}
