package dev.sebesta.dastlauncher.data.icons

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import dev.sebesta.dastlauncher.core.designsystem.shape.LocalAppIconShape
import dev.sebesta.dastlauncher.core.model.AppEntryId

@Composable
fun rememberIconsShown(ids: List<AppEntryId>, size: Dp): Boolean {
    val loader = LocalAppIconLoader.current as? PlatformAppIconLoader ?: return true
    val shape = LocalAppIconShape.current
    val sizePx = with(LocalDensity.current) { size.roundToPx() }
    val palette = rememberShownGlyphPalette()
    val shown by produceState(initialValue = false, loader, ids, shape, sizePx, palette) {
        loader.prefetchAsShown(ids, sizePx, shape, palette, keepForFirstScreen = true)
        value = true
    }
    return shown
}
