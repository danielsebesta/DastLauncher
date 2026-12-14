package dev.sebesta.dastlauncher.feature.glance

import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Home-owned actions the glance / home menu sheet needs. Home provides this around the header slot so the sheet
 * can open the widget picker, settings, favourites and widget options without a circular module dependency from
 * glance into home.
 */
data class GlanceHomeMenuHost(
    val onAddWidget: () -> Unit = {},
    val onOpenSettings: () -> Unit = {},
    /** Scrolls or focuses the favourites block; there is no separate favourites editor mode yet (H4 drag). */
    val onGoToFavourites: () -> Unit = {},
    val onMoveResizeWidget: () -> Unit = {},
    val widgetPlaced: Boolean = false,
    /** Opens home's edit mode that moves the clock and favourites up or down together. */
    val onMoveClockAndFavourites: () -> Unit = {},
)

@Suppress("CompositionLocalAllowlist")
val LocalGlanceHomeMenuHost = staticCompositionLocalOf { GlanceHomeMenuHost() }
