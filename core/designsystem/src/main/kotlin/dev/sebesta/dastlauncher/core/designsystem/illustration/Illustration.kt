package dev.sebesta.dastlauncher.core.designsystem.illustration

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Contactless
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material.icons.filled.WavingHand
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.ui.graphics.vector.ImageVector

enum class Illustration(
    internal val icons: List<ImageVector>,
    internal val draw: IllustrationScope.() -> Unit,
) {
    Welcome(listOf(Icons.Filled.WavingHand, Icons.Filled.Star), { welcome() }),
    HomeApp(listOf(Icons.Filled.Home), { homeApp() }),
    HomeAppDone(listOf(Icons.Filled.Home, Icons.Filled.Check), { homeAppDone() }),
    Permissions(
        listOf(Icons.Filled.VerifiedUser, Icons.Filled.Notifications, Icons.Filled.CalendarToday),
        { permissions() },
    ),
    RestrictedSettings(listOf(Icons.Filled.Shield, Icons.Filled.LockOpen), { restrictedSettings() }),
    WhatsNew(
        listOf(Icons.Filled.Campaign, Icons.Filled.RocketLaunch, Icons.Filled.CardGiftcard),
        { whatsNew() },
    ),
    Backup(listOf(Icons.Filled.Lock, Icons.Filled.Folder), { backup() }),
    Steps(
        listOf(Icons.AutoMirrored.Filled.DirectionsWalk, Icons.Filled.Favorite, Icons.Filled.Lock),
        { steps() },
    ),
    NoNotifications(listOf(Icons.Filled.Notifications, Icons.Filled.Check), { noNotifications() }),
    NothingFound(listOf(Icons.Filled.SearchOff), { nothingFound() }),
    EmptyFolder(listOf(Icons.Filled.FolderOpen, Icons.Filled.Add), { emptyFolder() }),
    ModesOverview(listOf(Icons.Filled.WbSunny, Icons.Filled.Bedtime), { modesOverview() }),
    ModesCustomize(listOf(Icons.Filled.Wallpaper, Icons.Outlined.VisibilityOff), { modesCustomize() }),
    ModesSchedule(
        listOf(Icons.Filled.Spa, Icons.Outlined.Schedule, Icons.Filled.Bedtime),
        { modesSchedule() },
    ),
    ModesNfc(listOf(Icons.Filled.Contactless, Icons.Filled.Check), { modesNfc() }),
    NoHiddenApps(listOf(Icons.Outlined.Visibility, Icons.Filled.Check), { noHiddenApps() }),
}
