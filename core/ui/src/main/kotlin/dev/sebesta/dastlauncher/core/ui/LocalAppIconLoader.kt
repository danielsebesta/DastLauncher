package dev.sebesta.dastlauncher.core.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import dev.sebesta.dastlauncher.data.icons.AppIconLoader

internal val LocalAppIconLoader = staticCompositionLocalOf<AppIconLoader?> { null }

/**
 * Makes [loader] the one that every [AppIcon] below draws with. Provide it once at the root of the app. Without a
 * loader, as in a test or a preview that does not need real icons, [AppIcon] draws the app's first letter.
 */
@Composable
fun ProvideAppIconLoader(loader: AppIconLoader?, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalAppIconLoader provides loader, content = content)
}
