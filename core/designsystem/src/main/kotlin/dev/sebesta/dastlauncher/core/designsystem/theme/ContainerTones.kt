package dev.sebesta.dastlauncher.core.designsystem.theme

import android.content.Context
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

@Immutable
internal data class ContainerTones(
    val primary30: Color,
    val primary90: Color,
    val secondary30: Color,
    val secondary90: Color,
    val tertiary30: Color,
    val tertiary90: Color,
)

@RequiresApi(Build.VERSION_CODES.S)
internal fun platformContainerTones(context: Context): ContainerTones = ContainerTones(
    primary30 = Color(context.getColor(android.R.color.system_accent1_700)),
    primary90 = Color(context.getColor(android.R.color.system_accent1_100)),
    secondary30 = Color(context.getColor(android.R.color.system_accent2_700)),
    secondary90 = Color(context.getColor(android.R.color.system_accent2_100)),
    tertiary30 = Color(context.getColor(android.R.color.system_accent3_700)),
    tertiary90 = Color(context.getColor(android.R.color.system_accent3_100)),
)

internal fun ColorScheme.withTonalContainers(tones: ContainerTones, darkTheme: Boolean): ColorScheme = if (darkTheme) {
    copy(
        primaryContainer = tones.primary30,
        onPrimaryContainer = tones.primary90,
        secondaryContainer = tones.secondary30,
        onSecondaryContainer = tones.secondary90,
        tertiaryContainer = tones.tertiary30,
        onTertiaryContainer = tones.tertiary90,
    )
} else {
    copy(
        primaryContainer = tones.primary90,
        onPrimaryContainer = tones.primary30,
        secondaryContainer = tones.secondary90,
        onSecondaryContainer = tones.secondary30,
        tertiaryContainer = tones.tertiary90,
        onTertiaryContainer = tones.tertiary30,
    )
}
