package dev.sebesta.dastlauncher.core.designsystem.shape

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf

val LocalAppIconShape = staticCompositionLocalOf { AppIconShape.System }

@Composable
fun ProvideAppIconShape(shape: AppIconShape, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalAppIconShape provides shape, content = content)
}
