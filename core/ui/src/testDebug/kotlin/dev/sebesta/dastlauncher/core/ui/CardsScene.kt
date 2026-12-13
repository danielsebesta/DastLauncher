package dev.sebesta.dastlauncher.core.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import dev.sebesta.dastlauncher.core.designsystem.component.Backdrop
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.testing.ScreenshotVariant
import dev.sebesta.dastlauncher.core.ui.notifications.NotificationAccessCard
import dev.sebesta.dastlauncher.core.ui.notifications.NotificationAccessExplanation
import dev.sebesta.dastlauncher.core.ui.notifications.RestrictedSettingsGuide
import dev.sebesta.dastlauncher.data.icons.PreviewAppIconLoader

internal const val LOADED_ICON_TAG = "loaded adaptive icon"
internal const val LOADED_LEGACY_TAG = "loaded legacy icon"

private val MapsId = AppEntryId("preview.maps", "Main", profileSerial = 0)
private val CalendarId = AppEntryId("preview.calendar", "MainActivity", profileSerial = 0)
private val MailId = AppEntryId("preview.mail", "InboxActivity", profileSerial = 0)
private val NotesId = AppEntryId("preview.notes", "Odd", profileSerial = 0)

/**
 * The card and explanation surfaces of this module, on fake entries only. The loaded icon scene is recorded in light
 * and dark only: the picture is fixed-size and text-free, so 200 % and RTL would only repeat it. Every other scene is
 * recorded in every [ScreenshotVariant].
 */
internal enum class CardsScene(val render: @Composable () -> Unit) {
    AppIconLetter({
        Row(
            modifier = Modifier.padding(Spacing.Large),
            horizontalArrangement = Arrangement.spacedBy(Spacing.Large),
        ) {
            AppIcon(id = MapsId, label = "Maps", shape = AppIconShape.Circle)
            AppIcon(id = CalendarId, label = "Calendar", shape = AppIconShape.RoundedSquare)
            AppIcon(id = MailId, label = "Mail", shape = AppIconShape.Circle, desaturated = true)
        }
    }),
    AppIconLoaded({
        val loader = PreviewAppIconLoader(LocalContext.current)
        ProvideAppIconLoader(loader) {
            Row(
                modifier = Modifier.padding(Spacing.Large),
                horizontalArrangement = Arrangement.spacedBy(Spacing.Large),
            ) {
                // An even-length activity name is an adaptive icon in the preview loader, an odd one legacy.
                AppIcon(
                    id = MapsId,
                    label = "Maps",
                    shape = AppIconShape.RoundedSquare,
                    modifier = Modifier.testTag(LOADED_ICON_TAG),
                )
                AppIcon(
                    id = NotesId,
                    label = "Notes",
                    shape = AppIconShape.Circle,
                    modifier = Modifier.testTag(LOADED_LEGACY_TAG),
                )
            }
        }
    }),
    NotificationAccessCard({
        NotificationAccessCard(onAllow = {}, onNotNow = {}, modifier = Modifier.padding(Spacing.Large))
    }),
    NotificationAccessCardOnWallpaper({
        NotificationAccessCard(
            onAllow = {},
            onNotNow = {},
            modifier = Modifier.padding(Spacing.Large),
            backdrop = Backdrop.Wallpaper,
        )
    }),
    RestrictedSettingsGuide({
        RestrictedSettingsGuide(
            onOpenAccess = {},
            onOpenAppInfo = {},
            modifier = Modifier.padding(Spacing.Large),
        )
    }),
    NotificationAccessExplanation({
        NotificationAccessExplanation(onContinue = {}, onOpenAccess = {}, onOpenAppInfo = {}, onNotNow = {})
    }),
    NotificationAccessExplanationSideloaded({
        NotificationAccessExplanation(
            onContinue = {},
            onOpenAccess = {},
            onOpenAppInfo = {},
            onNotNow = {},
            outsideStore = true,
        )
    }),
}
