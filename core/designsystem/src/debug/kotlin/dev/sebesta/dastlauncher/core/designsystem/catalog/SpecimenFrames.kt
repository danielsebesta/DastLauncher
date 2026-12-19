package dev.sebesta.dastlauncher.core.designsystem.catalog

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.sebesta.dastlauncher.core.designsystem.preview.LocalSampleWallpaper
import dev.sebesta.dastlauncher.core.designsystem.preview.WallpaperBackground
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing

@Composable
internal fun OnSampleWallpaper(content: @Composable () -> Unit) {
    WallpaperBackground(wallpaper = LocalSampleWallpaper.current, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(vertical = Spacing.Small)) { content() }
    }
}

@Composable
internal fun OnSurface(content: @Composable () -> Unit) {
    Surface(modifier = Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.surface) {
        Column(modifier = Modifier.padding(vertical = Spacing.Small)) { content() }
    }
}
