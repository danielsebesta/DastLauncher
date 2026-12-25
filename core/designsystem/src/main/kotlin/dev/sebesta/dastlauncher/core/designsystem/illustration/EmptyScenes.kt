@file:Suppress("MagicNumber")

package dev.sebesta.dastlauncher.core.designsystem.illustration

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.ui.geometry.Rect

internal fun IllustrationScope.noNotifications() {
    backdrop()
    phone { icon(Icons.Filled.Notifications, 500f, 510f, 260f, colors.strong) }
    endBadge(Icons.Filled.Check, 134f)
}

internal fun IllustrationScope.nothingFound() {
    backdrop()
    phone {
        frame(Rect(383f, 300f, 616f, 366f), corner = 33f, width = 8f, color = colors.line)
        listOf(420f, 502f).forEach { top ->
            frame(Rect(383f, top, 616f, top + 60f), corner = 16f, width = 8f, color = colors.line)
        }
    }
    largeBadge(Icons.Filled.SearchOff, 200f)
}

internal fun IllustrationScope.emptyFolder() {
    backdrop()
    icon(Icons.Filled.FolderOpen, 500f, 500f, 560f, colors.strong)
    endBadge(Icons.Filled.Add, 134f)
}

internal fun IllustrationScope.noHiddenApps() {
    backdrop()
    phone { icon(Icons.Outlined.Visibility, 500f, 510f, 260f, colors.strong) }
    endBadge(Icons.Filled.Check, 134f)
}
