package dev.sebesta.dastlauncher.core.designsystem.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import com.materialkolor.PaletteStyle
import com.materialkolor.dynamicColorScheme

internal val LocalMonochrome = staticCompositionLocalOf { false }

val GreyscaleFilter: ColorFilter = ColorFilter.colorMatrix(
    ColorMatrix(
        floatArrayOf(
            0.213f, 0.715f, 0.072f, 0f, 0f,
            0.213f, 0.715f, 0.072f, 0f, 0f,
            0.213f, 0.715f, 0.072f, 0f, 0f,
            0f, 0f, 0f, 1f, 0f,
        ),
    ),
)

@Composable
fun Modifier.greyInMonochrome(): Modifier =
    if (DastTheme.monochrome) graphicsLayer { colorFilter = GreyscaleFilter } else this

@Composable
fun MonochromeLook(enabled: Boolean, content: @Composable () -> Unit) {
    if (!enabled || DastTheme.monochrome) return content()
    val isDark = MaterialTheme.colorScheme.surface.luminance() < DARK_SURFACE_LUMINANCE
    val scheme = remember(isDark) { monochromeColorScheme(isDark, contrastLevel = 0.0) }
    CompositionLocalProvider(LocalMonochrome provides true) {
        MaterialTheme(colorScheme = scheme) { MonochromeContentColor(enabled = true, content) }
    }
}

@Composable
internal fun MonochromeContentColor(enabled: Boolean, content: @Composable () -> Unit) {
    if (!enabled) return content()
    CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface, content = content)
}

internal fun monochromeColorScheme(darkTheme: Boolean, contrastLevel: Double): ColorScheme = dynamicColorScheme(
    seedColor = Color.Gray,
    isDark = darkTheme,
    style = PaletteStyle.Monochrome,
    contrastLevel = clampContrastLevel(contrastLevel),
)

private const val DARK_SURFACE_LUMINANCE = 0.5f
