package dev.sebesta.dastlauncher.core.designsystem.theme

import android.content.Context
import android.os.Build
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.materialkolor.PaletteStyle
import com.materialkolor.dynamicColorScheme

@Composable
internal fun rememberDastColorScheme(
    colorSource: ColorSource,
    darkTheme: Boolean,
    pitchBlack: Boolean,
    wallpaperSeed: Color?,
): ColorScheme {
    val context = LocalContext.current
    return remember(colorSource, darkTheme, pitchBlack, wallpaperSeed, context) {
        val scheme = baseColorScheme(context, colorSource, darkTheme, wallpaperSeed)
        if (darkTheme && pitchBlack) scheme.toPitchBlack() else scheme
    }
}

private fun baseColorScheme(
    context: Context,
    colorSource: ColorSource,
    darkTheme: Boolean,
    wallpaperSeed: Color?,
): ColorScheme = when (colorSource) {
    ColorSource.Wallpaper -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else {
        seededColorScheme(wallpaperSeed ?: DefaultSeedColor, darkTheme)
    }

    is ColorSource.Seed -> seededColorScheme(colorSource.color, darkTheme)
}

private fun seededColorScheme(seed: Color, darkTheme: Boolean): ColorScheme = dynamicColorScheme(
    seedColor = seed,
    isDark = darkTheme,
    style = PaletteStyle.TonalSpot,
)
