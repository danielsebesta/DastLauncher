@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package dev.sebesta.dastlauncher.core.designsystem.shape

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalConfiguration

// MaterialShapes and RoundedPolygon.toShape are still experimental in Material 3 1.5.0. This file is the only
// place that opts in; everything else asks for shapes through these functions.

/** The [Shape] an app icon is clipped to. */
@Composable
fun AppIconShape.toShape(): Shape {
    val polygon = when (this) {
        AppIconShape.System -> return rememberSystemIconShape()
        AppIconShape.Circle -> MaterialShapes.Circle
        AppIconShape.RoundedSquare -> MaterialShapes.Square
        AppIconShape.Cookie4 -> MaterialShapes.Cookie4Sided
        AppIconShape.Cookie7 -> MaterialShapes.Cookie7Sided
        AppIconShape.Clover4 -> MaterialShapes.Clover4Leaf
        AppIconShape.Sunny -> MaterialShapes.Sunny
    }
    return polygon.toShape()
}

@Composable
private fun rememberSystemIconShape(): Shape {
    // A theme overlay that changes the mask recreates the activity, so the configuration is the right key.
    val configuration = LocalConfiguration.current
    return remember(configuration) { SystemIconMask.shape() }
}

/** The rail's letter bubble: a scalloped shape, one of the expressive moments. */
@Composable
fun letterBubbleShape(): Shape = MaterialShapes.Cookie9Sided.toShape()
