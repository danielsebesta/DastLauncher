package dev.sebesta.dastlauncher.feature.settings.backup

import dev.sebesta.dastlauncher.data.widgets.WidgetProfileKind
import dev.sebesta.dastlauncher.data.widgets.WidgetProviderIdentity
import dev.sebesta.dastlauncher.data.widgets.WidgetSurface
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetPlacement
import java.util.UUID
import dev.sebesta.dastlauncher.data.backup.ProfileKind as BackupProfileKind
import dev.sebesta.dastlauncher.data.backup.WidgetPlacement as BackupWidgetPlacement
import dev.sebesta.dastlauncher.data.backup.WidgetSurface as BackupWidgetSurface

internal fun BackupProfileKind.toWidgetProfileKind(): WidgetProfileKind = when (this) {
    BackupProfileKind.PERSONAL -> WidgetProfileKind.Personal
    BackupProfileKind.WORK -> WidgetProfileKind.Work
}

/** The popup owner a restored placement keeps; only an app-sheet widget can sit inside a popup. */
internal fun BackupWidgetPlacement.restoredHostAppKey(): String? =
    layout.hostAppKey?.takeIf { layout.surface == BackupWidgetSurface.APP_SHEET && it.isNotBlank() }

internal fun BackupWidgetPlacement.restoredStackId(): String? {
    if (layout.surface == BackupWidgetSurface.APP_SHEET || layout.fillsScreen || layout.replacesClock) return null
    return layout.stackId?.takeIf { it.isNotBlank() }
}

/** The placeholder a restored placement starts as: committed, unstacked, at [sortOrder] on its surface. */
internal fun BackupWidgetPlacement.toPlaceholder(
    sortOrder: Int,
    profileSerial: Long?,
): WidgetPlacement = WidgetPlacement(
    uuid = UUID.randomUUID().toString(),
    appWidgetId = null,
    provider = WidgetProviderIdentity(providerPackage, providerClass),
    profileKind = profileKind.toWidgetProfileKind(),
    profileSerial = profileSerial,
    surface = layout.surface.toWidgetSurface(),
    heightDp = layout.heightDp,
    savedLabel = layout.savedLabel,
    isPendingConfig = false,
    fullWidth = layout.fullWidth,
    sortOrder = sortOrder,
    fillsScreen = layout.fillsScreen,
    replacesClock = layout.replacesClock,
    stackId = null,
    stackOrder = 0,
    hostAppKey = restoredHostAppKey(),
)

internal fun BackupWidgetSurface.toWidgetSurface(): WidgetSurface = when (this) {
    BackupWidgetSurface.HOME_INLINE -> WidgetSurface.HomeInline
    BackupWidgetSurface.WIDGET_PAGE -> WidgetSurface.WidgetPage
    BackupWidgetSurface.APP_SHEET -> WidgetSurface.AppSheet
}
