@file:Suppress("MagicNumber")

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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect

internal fun IllustrationScope.modesOverview() {
    backdrop()
    launcherPhone()
    circle(151f, 307f, 95f, colors.strong)
    icon(Icons.Filled.WbSunny, 151f, 307f, 134f, colors.warm)
    circle(843f, 742f, 95f, colors.line)
    icon(Icons.Filled.Bedtime, 843f, 742f, 122f, colors.soft)
}

internal fun IllustrationScope.modesCustomize() {
    backdrop()
    launcherPhone()
    circle(151f, 307f, 95f, colors.strong)
    icon(Icons.Filled.Wallpaper, 151f, 307f, 122f, colors.warm)
    circle(843f, 742f, 95f, colors.line)
    icon(Icons.Outlined.VisibilityOff, 843f, 742f, 126f, colors.soft)
}

internal fun IllustrationScope.modesSchedule() {
    backdrop()
    phone {
        icon(Icons.Filled.Spa, 488f, 378f, 132f, colors.strong)
        favourites()
        rail()
        searchButton()
    }
    circle(828f, 208f, 95f, colors.warm)
    icon(Icons.Outlined.Schedule, 828f, 208f, 150f, colors.line)
    circle(843f, 742f, 95f, colors.line)
    icon(Icons.Filled.Bedtime, 843f, 742f, 122f, colors.soft)
}

internal fun IllustrationScope.modesNfc() {
    backdrop()
    phoneBack()
    circle(706f, 512f, 142f, colors.warm)
    icon(Icons.Filled.Contactless, 706f, 512f, 340f, colors.line)
    circle(846f, 204f, 80f, colors.strong)
    icon(Icons.Filled.Check, 846f, 204f, 112f, colors.warm)
}

private fun IllustrationScope.phoneBack() = turned(PHONE_BACK_TILT, Offset(328f, 517f)) {
    val body = Rect(184f, 238f, 472f, 796f)
    box(body, corner = 46f, color = colors.soft)
    frame(body, corner = 46f, width = 17f, color = colors.line)
    val camera = Rect(222f, 291f, 437f, 376f)
    frame(camera, corner = 42f, width = 11f, color = colors.line)
    box(Rect(243f, 309f, 351f, 359f), corner = 25f, color = colors.line)
    circle(270f, 334f, 13f, colors.soft)
    circle(324f, 334f, 13f, colors.soft)
}

private const val PHONE_BACK_TILT = 10f
