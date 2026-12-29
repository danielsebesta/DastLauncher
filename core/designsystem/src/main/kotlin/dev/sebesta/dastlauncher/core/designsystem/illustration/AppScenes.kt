@file:Suppress("MagicNumber")

package dev.sebesta.dastlauncher.core.designsystem.illustration

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color

internal fun IllustrationScope.whatsNew() {
    turned(-17f, Offset(59f, 44f)) {
        box(Rect(39f, 45f, 50f, 68f), 5f, colors.accent)
        box(Rect(28f, 32f, 56f, 54f), 9f, colors.strong)
        fill(colors.strong) {
            moveTo(46f, 32f)
            quadraticTo(57f, 32f, 72f, 21f)
            quadraticTo(79f, 16f, 79f, 24f)
            lineTo(79f, 62f)
            quadraticTo(79f, 70f, 72f, 65f)
            quadraticTo(57f, 54f, 46f, 54f)
        }
        box(Rect(45f, 31f, 49f, 55f), 2f, colors.soft)
        stroke(colors.accent, 4f) {
            moveTo(88f, 43f)
            lineTo(100f, 43f)
            moveTo(87f, 33f)
            lineTo(95f, 27f)
            moveTo(87f, 53f)
            lineTo(95f, 59f)
        }
    }
}

internal fun IllustrationScope.backup() {
    turned(-10f, Offset(58f, 45f)) {
        folder()
        stroke(colors.soft, 4f) {
            moveTo(51f, 56f)
            lineTo(51f, 38f)
            moveTo(44f, 45f)
            lineTo(51f, 38f)
            lineTo(58f, 45f)
        }
    }
    badge()
    lock(85f, 57f)
}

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
