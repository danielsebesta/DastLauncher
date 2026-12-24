@file:Suppress("MagicNumber")

package dev.sebesta.dastlauncher.core.designsystem.illustration

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.RocketLaunch

internal fun IllustrationScope.whatsNew() {
    backdrop()
    phone {
        icon(Icons.Filled.Campaign, 500f, 400f, 200f, colors.strong)
        favourites(top = 569f, widths = listOf(170f, 170f, 120f))
    }
    startBadge(Icons.Filled.RocketLaunch)
    topBadge(Icons.Filled.CardGiftcard)
}

internal fun IllustrationScope.backup() {
    backdrop()
    launcherPhone()
    topBadge(Icons.Filled.Lock)
    largeBadge(Icons.Filled.Folder)
}

internal fun IllustrationScope.steps() {
    backdrop()
    phone { icon(Icons.AutoMirrored.Filled.DirectionsWalk, 500f, 510f, 290f, colors.strong) }
    startBadge(Icons.Filled.Favorite, 116f)
    endBadge(Icons.Filled.Lock, 112f)
}
