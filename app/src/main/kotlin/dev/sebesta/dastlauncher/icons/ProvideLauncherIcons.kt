package dev.sebesta.dastlauncher.icons

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.sebesta.dastlauncher.core.designsystem.shape.ProvideAppIconShape
import dev.sebesta.dastlauncher.data.icons.ProvideAppIconLoader

/** Gives every app icon below the loader to draw with and the shape the user chose to cut it to. */
@Composable
fun ProvideLauncherIcons(icons: IconsViewModel = hiltViewModel(), content: @Composable () -> Unit) {
    val shape by icons.shape.collectAsStateWithLifecycle()
    ProvideAppIconShape(shape) {
        ProvideAppIconLoader(icons.loader, content)
    }
}
