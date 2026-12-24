package dev.sebesta.dastlauncher.core.designsystem.illustration

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Contactless
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.ui.graphics.vector.ImageVector

enum class Illustration(
    internal val icons: List<ImageVector>,
    internal val draw: IllustrationScope.() -> Unit,
) {
    ModesOverview(
        listOf(Icons.Filled.WbSunny, Icons.Filled.Bedtime),
        { modesOverview() },
    ),
    ModesCustomize(
        listOf(Icons.Filled.Wallpaper, Icons.Outlined.VisibilityOff),
        { modesCustomize() },
    ),
    ModesSchedule(
        listOf(
            Icons.Filled.Spa,
            Icons.Outlined.Schedule,
            Icons.Filled.Bedtime,
        ),
        { modesSchedule() },
    ),
    ModesNfc(
        listOf(Icons.Filled.Contactless, Icons.Filled.Check),
        { modesNfc() },
    ),
}
