package dev.sebesta.dastlauncher.data.icons

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.icons.conversion.IconConversion

@Composable
internal fun rememberAdjustedIcon(
    loader: AppIconLoader,
    id: AppEntryId,
    conversion: IconConversion,
    shape: AppIconShape,
    size: Dp,
): RenderedIcon? {
    val style by loader.shownStyle.collectAsState()
    val request = IconRequest(
        id = id,
        mask = if (shape == AppIconShape.System) IconMask.System else IconMask.None,
        style = style,
        sizePx = with(LocalDensity.current) { size.roundToPx().coerceIn(1, IconRequest.MAX_SIZE_PX) },
        glyphTintPalette = rememberShownGlyphPalette(),
        appIconShape = shape,
    )
    val wanted by rememberUpdatedState(request to conversion)
    val anyRevision by loader.revision.collectAsState()
    val revision = remember(anyRevision, loader, id.packageName) { loader.revisionOf(id.packageName) }
    val adjustment = remember(loader, id, revision) { (loader as? IconAdjuster)?.adjust(id) }
    val icon by produceState<RenderedIcon?>(initialValue = null, adjustment) {
        if (adjustment == null) return@produceState
        snapshotFlow { wanted }.collect { (request, conversion) -> value = adjustment.render(request, conversion) }
    }
    return icon
}
