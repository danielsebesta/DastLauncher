package dev.sebesta.dastlauncher.feature.glance

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.LayoutDirection
import dev.sebesta.dastlauncher.core.ui.WidgetSlotState

data class GlanceHomeMenuHost(
    val onAddWidget: () -> Unit = {},
    val onOpenSettings: () -> Unit = {},
    val onOpenSearch: () -> Unit = {},
    val onLockScreen: () -> Unit = {},
    val onGoToFavourites: () -> Unit = {},
    val onMoveResizeWidget: () -> Unit = {},
    val widgetPlaced: Boolean = false,
    val onMoveClockAndFavourites: () -> Unit = {},
    val clockWidgetSlot: WidgetSlotState? = null,
    val sheetLayoutDirection: LayoutDirection? = null,
    val modeEnd: GlanceModeEnd? = null,
    val onChangeMode: () -> Unit = {},
)

@Suppress("CompositionLocalAllowlist")
val LocalGlanceHomeMenuHost = staticCompositionLocalOf { GlanceHomeMenuHost() }
