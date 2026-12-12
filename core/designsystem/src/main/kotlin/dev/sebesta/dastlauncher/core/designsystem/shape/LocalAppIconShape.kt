package dev.sebesta.dastlauncher.core.designsystem.shape

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf

/** The shape every app icon below takes unless it is given another one. */
val LocalAppIconShape = staticCompositionLocalOf { AppIconShape.System }

/** Makes [shape] the one every app icon below is cut to. Provide it once at the root of the app. */
@Composable
fun ProvideAppIconShape(shape: AppIconShape, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalAppIconShape provides shape, content = content)
}
