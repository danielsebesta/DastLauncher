package dev.sebesta.dastlauncher.data.icons

import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.icons.symbols.IconGlyphTintPalette

internal data class IconRequest(
    val id: AppEntryId,
    val mask: IconMask,
    val style: IconStyle,
    val sizePx: Int,
    val glyphTintPalette: IconGlyphTintPalette = IconGlyphTintPalette.Untinted,
    val appIconShape: AppIconShape = AppIconShape.System,
) {
    companion object {
        const val MAX_SIZE_PX = 512
    }
}
