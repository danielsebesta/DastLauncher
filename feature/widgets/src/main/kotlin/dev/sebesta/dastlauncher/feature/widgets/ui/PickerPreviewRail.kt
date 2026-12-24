package dev.sebesta.dastlauncher.feature.widgets.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import dev.sebesta.dastlauncher.core.model.RailLook
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.core.ui.rail.RailEntry
import dev.sebesta.dastlauncher.core.ui.rail.RailEntryKind
import dev.sebesta.dastlauncher.core.ui.rail.RailSetup
import dev.sebesta.dastlauncher.core.ui.rail.RailTokens
import dev.sebesta.dastlauncher.core.ui.rail.RailWindow
import dev.sebesta.dastlauncher.core.ui.rail.extraTouchWidth
import dev.sebesta.dastlauncher.core.ui.rail.railLayout

@Composable
internal fun pickerPreviewRail(thumbSide: ThumbSide = ThumbSide.Right, look: RailLook = RailLook()): RailSetup {
    val entries = listOf(RailEntry("favourites", "", RailEntryKind.Favourites)) +
        ('A'..'Z').map { RailEntry("$it", "$it", RailEntryKind.Section) } +
        RailEntry("settings", "", RailEntryKind.Settings)
    val size = LocalWindowInfo.current.containerSize
    val window = RailWindow(size.width.toFloat(), size.height.toFloat(), 0f, 0f, 0f, 0f)
    val layout = LocalDensity.current.railLayout(
        window = window,
        entryCount = entries.size,
        touchWidth = RailTokens.TouchWidth + look.extraTouchWidth,
        thumbSide = thumbSide,
        look = look,
    )
    return RailSetup(entries, layout)
}
