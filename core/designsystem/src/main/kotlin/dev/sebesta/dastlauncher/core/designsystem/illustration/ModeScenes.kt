@file:Suppress("MagicNumber")

package dev.sebesta.dastlauncher.core.designsystem.illustration

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect

internal fun IllustrationScope.modesNfc() {
    turned(-12f, Offset(51f, 44f)) {
        box(Rect(33f, 14f, 69f, 74f), 8f, colors.strong)
        box(Rect(38f, 19f, 58f, 30f), 6f, colors.soft)
        circle(44f, 24.5f, 3f, colors.strong)
        circle(52f, 24.5f, 3f, colors.strong)
    }
    turned(12f, Offset(82f, 47f)) {
        box(Rect(59f, 25f, 105f, 69f), 12f, colors.soft)
        box(Rect(63f, 29f, 101f, 65f), 9f, colors.accent)
        stroke(colors.onAccent, 3f) {
            repeat(3) { wave ->
                val x = 74f + wave * 6
                val radius = 4f + wave * 3
                moveTo(x, 47f - radius)
                quadraticTo(x + radius, 47f, x, 47f + radius)
            }
        }
    }
}
