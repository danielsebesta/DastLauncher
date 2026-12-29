@file:Suppress("MagicNumber")

package dev.sebesta.dastlauncher.core.designsystem.illustration

internal fun IllustrationScope.badge(x: Float = 85f, y: Float = 57f) {
    circle(x, y, 21f, colors.soft)
    circle(x, y, 17f, colors.accent)
}

internal fun IllustrationScope.checked(x: Float = 85f, y: Float = 57f) {
    badge(x, y)
    stroke(colors.onAccent, 4.5f) {
        moveTo(x - 8, y)
        lineTo(x - 3, y + 5)
        lineTo(x + 8, y - 6)
    }
}
