package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.compose.foundation.ScrollState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.positionInRoot
import kotlin.math.roundToInt

/** The scrolling of one settings page, as a row needs it to bring itself into view. */
internal class SettingsPageScroll(private val state: ScrollState) {
    var viewportTop by mutableFloatStateOf(0f)

    /** How far down the page's content [row] sits, whatever is scrolled into view right now. */
    fun offsetOf(row: LayoutCoordinates): Float = row.positionInRoot().y - viewportTop + state.value

    suspend fun reveal(offset: Float, animate: Boolean) {
        val target = offset.roundToInt().coerceAtLeast(0)
        if (animate) state.animateScrollTo(target) else state.scrollTo(target)
    }
}

internal val LocalSettingsPageScroll = staticCompositionLocalOf<SettingsPageScroll?> { null }
