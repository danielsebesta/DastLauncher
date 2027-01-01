@file:Suppress("MagicNumber")

package dev.sebesta.dastlauncher.core.designsystem.illustration

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color

internal fun IllustrationScope.steps() {
    turned(-15f, Offset(48f, 51f)) {
        footprint(48f, 27f, colors.strong)
    }
    turned(15f, Offset(80f, 36f)) {
        footprint(80f, 15f, colors.accent)
    }
}

private fun IllustrationScope.footprint(x: Float, y: Float, color: Color) {
    fill(color) {
        moveTo(x - 9, y + 24)
        cubicTo(x - 15, y + 12, x - 11, y, x, y)
        cubicTo(x + 11, y, x + 15, y + 12, x + 9, y + 24)
        close()
    }
    fill(color) {
        moveTo(x - 8, y + 29)
        lineTo(x + 8, y + 29)
        cubicTo(x + 11, y + 49, x - 11, y + 49, x - 8, y + 29)
        close()
    }
}
