package dev.sebesta.dastlauncher.core.designsystem.theme

import android.app.UiModeManager
import android.content.Context
import android.os.Build
import android.os.Handler
import android.os.Looper
import androidx.annotation.RequiresApi
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.materialkolor.PaletteStyle
import com.materialkolor.dynamicColorScheme
import java.util.concurrent.Executor

private const val MIN_CONTRAST_LEVEL = -1.0
private const val MAX_CONTRAST_LEVEL = 1.0
private const val DEFAULT_CONTRAST_LEVEL = 0.0
private const val MEDIUM_CONTRAST_LEVEL = 0.5

@Composable
internal fun rememberDastColorScheme(
    colorSource: ColorSource,
    darkTheme: Boolean,
    pitchBlack: Boolean,
    wallpaperSeed: Color?,
    monochrome: Boolean = false,
): ColorScheme {
    val context = LocalContext.current
    val contrastLevel = rememberSystemContrastLevel()
    return remember(colorSource, darkTheme, pitchBlack, wallpaperSeed, context, contrastLevel, monochrome) {
        val scheme = if (monochrome) {
            monochromeColorScheme(darkTheme, contrastLevel)
        } else {
            baseColorScheme(context, colorSource, darkTheme, wallpaperSeed, contrastLevel)
        }
        if (darkTheme && pitchBlack) scheme.toPitchBlack() else scheme
    }
}

@Composable
internal fun rememberSystemContrastLevel(): Double {
    val context = LocalContext.current
    val uiModeManager = remember(context) { context.getSystemService(UiModeManager::class.java) }
    var contrastLevel by remember(uiModeManager) { mutableDoubleStateOf(systemContrastLevel(uiModeManager)) }
    DisposableEffect(uiModeManager) {
        if (uiModeManager == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            onDispose { }
        } else {
            val listener = UiModeManager.ContrastChangeListener { contrast ->
                contrastLevel = clampContrastLevel(contrast.toDouble())
            }
            val executor = Executor { command -> Handler(Looper.getMainLooper()).post(command) }
            uiModeManager.addContrastChangeListener(executor, listener)
            onDispose { uiModeManager.removeContrastChangeListener(listener) }
        }
    }
    return contrastLevel
}

internal fun systemContrastLevel(uiModeManager: UiModeManager?): Double {
    if (uiModeManager == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
        return DEFAULT_CONTRAST_LEVEL
    }
    return clampContrastLevel(uiModeManager.contrast.toDouble())
}

internal fun clampContrastLevel(contrastLevel: Double): Double = if (contrastLevel.isFinite()) {
    contrastLevel.coerceIn(MIN_CONTRAST_LEVEL, MAX_CONTRAST_LEVEL)
} else {
    DEFAULT_CONTRAST_LEVEL
}

private fun baseColorScheme(
    context: Context,
    colorSource: ColorSource,
    darkTheme: Boolean,
    wallpaperSeed: Color?,
    contrastLevel: Double,
): ColorScheme = when (colorSource) {
    ColorSource.Wallpaper -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        wallpaperColorScheme(context, darkTheme, contrastLevel)
    } else {
        seededColorScheme(wallpaperSeed ?: DefaultSeedColor, darkTheme, contrastLevel)
    }

    is ColorSource.Seed -> seededColorScheme(colorSource.color, darkTheme, contrastLevel)
}

@RequiresApi(Build.VERSION_CODES.S)
private fun wallpaperColorScheme(context: Context, darkTheme: Boolean, contrastLevel: Double): ColorScheme {
    val platform = if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    return if (contrastLevel < MEDIUM_CONTRAST_LEVEL) {
        platform.withTonalContainers(platformContainerTones(context), darkTheme)
    } else {
        platform
    }
}

internal fun seededColorScheme(
    seed: Color,
    darkTheme: Boolean,
    contrastLevel: Double,
): ColorScheme = dynamicColorScheme(
    seedColor = seed,
    isDark = darkTheme,
    style = PaletteStyle.TonalSpot,
    contrastLevel = clampContrastLevel(contrastLevel),
)
