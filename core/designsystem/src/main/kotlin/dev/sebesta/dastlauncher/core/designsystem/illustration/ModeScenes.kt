@file:Suppress("MagicNumber")

package dev.sebesta.dastlauncher.core.designsystem.illustration

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect

internal fun IllustrationScope.modesOverview() {
    circle(48f, 39f, 14f, colors.strong)
    repeat(8) { ray ->
        turned(ray * 45f, Offset(48f, 39f)) {
            box(Rect(45.5f, 14f, 50.5f, 21f), 2.5f, colors.strong)
        }
    }
    moon(88f, 52f)
}

internal fun IllustrationScope.modesCustomize() {
    turned(9f, Offset(68f, 42f)) {
        box(Rect(42f, 17f, 96f, 59f), 8f, colors.accent)
    }
    turned(-10f, Offset(57f, 46f)) {
        box(Rect(24f, 21f, 90f, 72f), 12f, colors.soft)
        box(Rect(28f, 25f, 86f, 68f), 8f, colors.strong)
        circle(69f, 37f, 6f, colors.soft)
        fill(colors.soft) {
            moveTo(35f, 60f)
            lineTo(49f, 41f)
            quadraticTo(51f, 38f, 53f, 41f)
            lineTo(63f, 54f)
            lineTo(68f, 49f)
            quadraticTo(70f, 47f, 72f, 50f)
            lineTo(79f, 60f)
            close()
        }
    }
}

internal fun IllustrationScope.modesSchedule() {
    circle(56f, 43f, 26f, colors.strong)
    stroke(colors.soft, 5f) {
        moveTo(56f, 27f)
        lineTo(56f, 43f)
        lineTo(45f, 49f)
    }
    circle(85f, 55f, 20f, colors.soft)
    moon(85f, 55f)
}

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
