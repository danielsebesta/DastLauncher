package dev.sebesta.dastlauncher.feature.glance

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.LayoutDirection
import dev.sebesta.dastlauncher.core.ui.WidgetSlotState

/**
 * Home-owned actions the glance header and its menu sheet need. Home provides this around the header slot so
 * search, the lock service, the widget picker, settings, favourites and widget options work without a circular
 * module dependency from glance into home.
 */
data class GlanceHomeMenuHost(
    val onAddWidget: () -> Unit = {},
    val onOpenSettings: () -> Unit = {},
    /** A header tap bound to Open search: the host shows its search surface. */
    val onOpenSearch: () -> Unit = {},
    /** A header tap bound to Lock screen: the host runs its lock request, which checks the service. */
    val onLockScreen: () -> Unit = {},
    /** Scrolls or focuses the favourites block; there is no separate favourites editor mode yet (H4 drag). */
    val onGoToFavourites: () -> Unit = {},
    val onMoveResizeWidget: () -> Unit = {},
    val widgetPlaced: Boolean = false,
    /** Opens home's edit mode that moves the clock and favourites up or down together. */
    val onMoveClockAndFavourites: () -> Unit = {},
    /**
     * Where a widget standing in for the clock reports its bounds and long-press, so home's arbiter treats a
     * touch on it as the widget's. Null while the clock itself is shown.
     */
    val clockWidgetSlot: WidgetSlotState? = null,
    /**
     * The language's own layout direction, for the sheets the header opens. Home lays the header out left to right
     * to keep it on the rows' axis, but a sheet is a page of text and must read right to left where the language
     * does. Null keeps the direction around the header.
     */
    val sheetLayoutDirection: LayoutDirection? = null,
)

@Suppress("CompositionLocalAllowlist")
val LocalGlanceHomeMenuHost = staticCompositionLocalOf { GlanceHomeMenuHost() }
