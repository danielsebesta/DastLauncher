@file:Suppress("MagicNumber")

package dev.sebesta.dastlauncher.core.designsystem.illustration

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect

internal fun IllustrationScope.welcome() {
    turned(-24f, Offset(61f, 46f)) {
        box(Rect(43f, 36f, 81f, 70f), 17f, colors.strong)
        listOf(26f, 19f, 22f, 29f).forEachIndexed { index, top ->
            val left = 43f + index * 10
            box(Rect(left, top, left + 8, 52f), 4f, colors.strong)
        }
        stroke(colors.strong, 10f) {
            moveTo(36f, 38f)
            lineTo(49f, 57f)
        }
        stroke(colors.soft, 3f) {
            moveTo(45f, 44f)
            quadraticTo(55f, 46f, 56f, 56f)
        }
    }
    stroke(colors.accent, 4f) {
        moveTo(81f, 22f)
        quadraticTo(90f, 26f, 92f, 36f)
        moveTo(88f, 17f)
        quadraticTo(99f, 23f, 101f, 33f)
    }
}

internal fun IllustrationScope.homeApp() = house(64f)

internal fun IllustrationScope.homeAppDone() {
    house(52f)
    checked(88f, 56f)
}

private fun IllustrationScope.house(x: Float) {
    box(Rect(x - 23, 38f, x + 23, 66f), 7f, colors.strong)
    fill(colors.strong) {
        moveTo(x - 29, 40f)
        lineTo(x - 5, 21f)
        quadraticTo(x, 17f, x + 5, 21f)
        lineTo(x + 29, 40f)
        quadraticTo(x + 34, 46f, x + 26, 46f)
        lineTo(x - 26, 46f)
        quadraticTo(x - 34, 46f, x - 29, 40f)
    }
    box(Rect(x - 8, 45f, x + 8, 61f), 8f, colors.soft)
    box(Rect(x - 8, 53f, x + 8, 67f), 0f, colors.soft)
    circle(x, 34f, 4f, colors.soft)
}

internal fun IllustrationScope.permissions() {
    turned(-10f, Offset(56f, 44f)) {
        fill(colors.strong) {
            moveTo(32f, 31f)
            quadraticTo(32f, 27f, 36f, 26f)
            lineTo(53f, 19f)
            quadraticTo(56f, 18f, 59f, 19f)
            lineTo(76f, 26f)
            quadraticTo(80f, 27f, 80f, 31f)
            cubicTo(80f, 54f, 72f, 63f, 56f, 70f)
            cubicTo(40f, 63f, 32f, 54f, 32f, 31f)
        }
        circle(56f, 39f, 7f, colors.soft)
        box(Rect(53f, 40f, 59f, 54f), 3f, colors.soft)
    }
    checked()
}

internal fun IllustrationScope.restrictedSettings() {
    turned(-9f, Offset(56f, 44f)) {
        box(Rect(29f, 24f, 83f, 64f), 11f, colors.strong)
        box(Rect(37f, 35f, 75f, 39f), 2f, colors.soft)
        box(Rect(37f, 49f, 75f, 53f), 2f, colors.soft)
        circle(62f, 37f, 6f, colors.soft)
        circle(47f, 51f, 6f, colors.soft)
    }
    badge()
    lock(85f, 57f, open = true)
}
