@file:Suppress("MagicNumber")

package dev.sebesta.dastlauncher.core.designsystem.illustration

import androidx.compose.ui.graphics.vector.ImageVector

internal fun IllustrationScope.startBadge(symbol: ImageVector, size: Float = 122f) {
    circle(151f, 307f, 95f, colors.strong)
    icon(symbol, 151f, 307f, size, colors.warm)
}

internal fun IllustrationScope.topBadge(symbol: ImageVector, size: Float = 122f) {
    circle(828f, 208f, 95f, colors.warm)
    icon(symbol, 828f, 208f, size, colors.line)
}

internal fun IllustrationScope.endBadge(symbol: ImageVector, size: Float = 122f) {
    circle(843f, 742f, 95f, colors.line)
    icon(symbol, 843f, 742f, size, colors.soft)
}

internal fun IllustrationScope.largeBadge(symbol: ImageVector, size: Float = 190f) {
    circle(773f, 767f, 147f, colors.strong)
    icon(symbol, 773f, 767f, size, colors.warm)
}
