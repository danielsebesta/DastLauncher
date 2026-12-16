package dev.sebesta.dastlauncher.data.icons

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import dev.sebesta.dastlauncher.data.icons.symbols.IconGlyphTintPalette

internal val LocalAppIconLoader = staticCompositionLocalOf<AppIconLoader?> { null }

/**
 * Makes [loader] the one that every [AppIcon] below draws with. Provide it once at the root of the app. Without a
 * loader, as in a test or a preview that does not need real icons, [AppIcon] draws the app's first letter.
 */
@Composable
fun ProvideAppIconLoader(loader: AppIconLoader?, content: @Composable () -> Unit) {
    if (loader is PlatformAppIconLoader) {
        val scheme = MaterialTheme.colorScheme
        val palette = remember(scheme) {
            IconGlyphTintPalette.fromCompose(
                onPrimaryContainer = scheme.onPrimaryContainer,
                onSecondaryContainer = scheme.onSecondaryContainer,
                onTertiaryContainer = scheme.onTertiaryContainer,
                onSurfaceVariant = scheme.onSurfaceVariant,
            )
        }
        SideEffect { loader.updateGlyphTintPalette(palette) }
    }
    CompositionLocalProvider(LocalAppIconLoader provides loader, content = content)
}

/** Returns the active [AppIconPreloader], or [AppIconPreloader.NoOp] when no loader is provided. */
@Composable
fun rememberAppIconPreloader(): AppIconPreloader = LocalAppIconLoader.current?.preloader ?: AppIconPreloader.NoOp
