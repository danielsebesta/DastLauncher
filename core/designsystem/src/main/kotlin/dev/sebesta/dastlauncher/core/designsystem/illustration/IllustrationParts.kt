@file:Suppress("MagicNumber")

package dev.sebesta.dastlauncher.core.designsystem.illustration

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect

internal fun IllustrationScope.flower() =
    scallop(Offset(64f, 44f), radius = 37f, wave = 2.4f, lobes = 8, color = colors.soft)

internal fun IllustrationScope.folder() {
    fill(colors.strong) {
        moveTo(29f, 34f)
        quadraticTo(29f, 26f, 37f, 26f)
        lineTo(49f, 26f)
        cubicTo(55f, 26f, 54f, 32f, 60f, 32f)
        lineTo(80f, 32f)
        quadraticTo(87f, 32f, 87f, 39f)
        lineTo(87f, 57f)
        quadraticTo(87f, 65f, 79f, 65f)
        lineTo(37f, 65f)
        quadraticTo(29f, 65f, 29f, 57f)
        close()
    }
}

internal fun IllustrationScope.lock(x: Float, y: Float, open: Boolean = false) {
    stroke(colors.onAccent, 3.5f) {
        moveTo(x - 6, y)
        lineTo(x - 6, y - 5)
        cubicTo(x - 6, y - 13, x + 6, y - 13, x + 6, y - 5)
        if (!open) lineTo(x + 6, y)
    }
    box(Rect(x - 10, y - 1, x + 10, y + 11), 4f, colors.onAccent)
    circle(x, y + 5, 2f, colors.accent)
}

internal fun IllustrationScope.moon(x: Float, y: Float) {
    circle(x, y, 16f, colors.accent)
    circle(x + 7, y - 6, 13f, colors.soft)
}
