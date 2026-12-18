package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import dev.sebesta.dastlauncher.core.model.AppEntry

@Composable
internal fun rememberRowPopup(
    app: AppEntry,
    layer: RowLayer,
    id: String,
    environment: RowEnvironment,
): () -> Unit {
    val bounds = environment.bounds
    return remember(bounds, layer, id, app, environment) {
        {
            bounds.boundsOf(layer, id)?.let { environment.onRowPopup(app, it.toSourceBounds()) }
            Unit
        }
    }
}
