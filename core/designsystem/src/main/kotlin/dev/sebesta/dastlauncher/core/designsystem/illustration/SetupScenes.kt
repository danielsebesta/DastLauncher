@file:Suppress("MagicNumber")

package dev.sebesta.dastlauncher.core.designsystem.illustration

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.WavingHand
import androidx.compose.ui.geometry.Rect

internal fun IllustrationScope.welcome() {
    backdrop()
    launcherPhone()
    startBadge(Icons.Filled.WavingHand)
    topBadge(Icons.Filled.Star, 134f)
}

internal fun IllustrationScope.homeApp() {
    backdrop()
    launcherPhone()
    largeBadge(Icons.Filled.Home, 206f)
}

internal fun IllustrationScope.homeAppDone() {
    homeApp()
    topBadge(Icons.Filled.Check, 134f)
}

internal fun IllustrationScope.permissions() {
    backdrop()
    phone {
        icon(Icons.Filled.VerifiedUser, 500f, 400f, 200f, colors.strong)
        favourites(top = 569f, widths = listOf(170f, 170f, 120f))
    }
    startBadge(Icons.Filled.Notifications)
    endBadge(Icons.Filled.CalendarToday, 108f)
}

internal fun IllustrationScope.restrictedSettings() {
    backdrop()
    phone { settingsRows() }
    startBadge(Icons.Filled.Shield)
    endBadge(Icons.Filled.LockOpen, 112f)
}

private fun IllustrationScope.settingsRows() {
    listOf(385f, 549f).forEach { top ->
        frame(Rect(383f, top, 616f, top + 65f), corner = 16f, width = 8f, color = colors.line)
        box(Rect(405f, top + 24f, 531f, top + 41f), corner = 8f, color = colors.line)
    }
    box(Rect(383f, 467f, 616f, 532f), corner = 16f, color = colors.strong)
    box(Rect(405f, 492f, 503f, 508f), corner = 8f, color = colors.warm)
    box(Rect(537f, 483f, 599f, 516f), corner = 16.5f, color = colors.warm)
    circle(582f, 499.5f, 12f, colors.strong)
}
