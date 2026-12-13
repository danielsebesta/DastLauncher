package dev.sebesta.dastlauncher.data.icons

import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.icons.symbols.IconGlyphTintPalette

/** One icon to draw: which entry, which picture of it and how many pixels square. */
internal data class IconRequest(
    val id: AppEntryId,
    val mask: IconMask,
    val style: IconStyle,
    val sizePx: Int,
    val glyphTintPalette: IconGlyphTintPalette = IconGlyphTintPalette.Untinted,
    val appIconShape: AppIconShape = AppIconShape.System,
) {
    companion object {
        // A launcher icon is a few dozen dp; anything larger is a mistake that would only cost memory.
        const val MAX_SIZE_PX = 512
    }
}
