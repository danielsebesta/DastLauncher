package dev.sebesta.dastlauncher.data.icons

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf

internal val LocalAppIconLoader = staticCompositionLocalOf<AppIconLoader?> { null }

@Composable
fun ProvideAppIconLoader(loader: AppIconLoader?, content: @Composable () -> Unit) {
    if (loader is PlatformAppIconLoader) {
        val palette = rememberShownGlyphPalette()
        SideEffect { loader.updateGlyphTintPalette(palette) }
    }
    CompositionLocalProvider(LocalAppIconLoader provides loader, content = content)
}

@Composable
fun rememberAppIconPreloader(): AppIconPreloader = LocalAppIconLoader.current?.preloader ?: AppIconPreloader.NoOp
