@file:Suppress("MagicNumber")

package dev.sebesta.dastlauncher.core.designsystem.illustration

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect

internal fun IllustrationScope.noNotifications() {
    turned(-16f, Offset(56f, 48f)) {
        circle(56f, 63f, 8f, colors.accent)
        circle(56f, 24f, 4f, colors.strong)
        fill(colors.strong) {
            moveTo(35f, 47f)
            cubicTo(35f, 17f, 77f, 17f, 77f, 47f)
            cubicTo(77f, 53f, 79f, 55f, 82f, 58f)
            cubicTo(84f, 60f, 83f, 64f, 79f, 64f)
            lineTo(33f, 64f)
            cubicTo(29f, 64f, 28f, 60f, 30f, 58f)
            cubicTo(33f, 55f, 35f, 53f, 35f, 47f)
        }
        stroke(colors.soft, 4f) {
            moveTo(43f, 44f)
            quadraticTo(44f, 36f, 52f, 34f)
        }
    }
    checked()
}

internal fun IllustrationScope.nothingFound() {
    stroke(colors.strong, 10f) {
        moveTo(68f, 51f)
        lineTo(86f, 66f)
    }
    circle(54f, 39f, 23f, colors.strong)
    circle(54f, 39f, 16f, colors.soft)
    stroke(colors.accent, 4.5f) {
        moveTo(49f, 34f)
        lineTo(59f, 44f)
        moveTo(59f, 34f)
        lineTo(49f, 44f)
    }
}

internal fun IllustrationScope.emptyFolder() {
    turned(-8f, Offset(58f, 45f)) {
        folder()
        box(Rect(34f, 37f, 82f, 57f), 4f, colors.soft)
        fill(colors.strong) {
            moveTo(30f, 60f)
            lineTo(38f, 44f)
            quadraticTo(39f, 41f, 44f, 41f)
            lineTo(88f, 41f)
            quadraticTo(94f, 41f, 92f, 47f)
            lineTo(86f, 60f)
            lineTo(40f, 63f)
        }
    }
    badge()
    stroke(colors.onAccent, 4.5f) {
        moveTo(77f, 57f)
        lineTo(93f, 57f)
        moveTo(85f, 49f)
        lineTo(85f, 65f)
    }
}

internal fun IllustrationScope.noHiddenApps() {
    fill(colors.strong) {
        moveTo(23f, 43f)
        cubicTo(40f, 14f, 75f, 14f, 92f, 43f)
        cubicTo(75f, 72f, 40f, 72f, 23f, 43f)
    }
    circle(57f, 43f, 15f, colors.soft)
    circle(57f, 43f, 9f, colors.strong)
    circle(61f, 39f, 3f, colors.soft)
    checked(88f, 58f)
}
