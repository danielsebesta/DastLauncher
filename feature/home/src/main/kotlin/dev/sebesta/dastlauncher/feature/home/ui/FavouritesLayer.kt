package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.feature.home.R
import dev.sebesta.dastlauncher.feature.home.data.HomeApp
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import dev.sebesta.dastlauncher.feature.home.data.ThumbSide

/**
 * The favourites, anchored to the bottom so the block grows upward (home and rail spec rule 4). The glance header
 * will sit above it; until then the space shows the wallpaper.
 */
@Composable
internal fun FavouritesLayer(
    favourites: List<HomeApp>,
    environment: RowEnvironment,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    if (favourites.isEmpty()) {
        Box(modifier.fillMaxSize().padding(contentPadding), contentAlignment = Alignment.BottomCenter) {
            Text(
                text = stringResource(R.string.home_empty_favourites),
                style = MaterialTheme.typography.bodyLarge,
                color = onWallpaperVariant(),
                textAlign = if (environment.thumbSide == ThumbSide.Right) TextAlign.Right else TextAlign.Left,
                modifier = Modifier.fillMaxWidth().padding(vertical = HomeTokens.RowVerticalPadding),
            )
        }
        return
    }
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.Bottom,
    ) {
        items(favourites, key = { rowId(it.key) }) { app ->
            AppRow(app, RowLayer.Favourites, environment, alpha = { 1f })
        }
    }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun FavouritesLayerPreview() {
    DastLauncherTheme {
        FavouritesLayer(
            favourites = PreviewData.favourites,
            environment = previewEnvironment(rememberCoroutineScope(), ThumbSide.Right),
            contentPadding = railPadding(ThumbSide.Right, stripWidth = 48.dp),
        )
    }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun FavouritesLayerEmptyPreview() {
    DastLauncherTheme {
        FavouritesLayer(
            favourites = emptyList(),
            environment = previewEnvironment(rememberCoroutineScope(), ThumbSide.Left),
            contentPadding = railPadding(ThumbSide.Left, stripWidth = 48.dp),
        )
    }
}
