package dev.sebesta.dastlauncher.core.ui.launch

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ImageBitmap

class LandingSpot internal constructor(private val icon: PlacedIcon, val bounds: Rect) {
    val target: Any get() = icon.target

    var isCovered: Boolean by icon::covered

    internal fun isOn(other: PlacedIcon): Boolean = other === icon

    suspend fun picture(): ImageBitmap = icon.picture()
}
