package dev.sebesta.dastlauncher.feature.settings.backup

import dev.sebesta.dastlauncher.data.backup.StoredProfile
import dev.sebesta.dastlauncher.data.backup.StoredWidget
import dev.sebesta.dastlauncher.data.backup.WidgetLayout
import dev.sebesta.dastlauncher.data.widgets.WidgetProfileKind
import dev.sebesta.dastlauncher.data.widgets.WidgetSurface
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetPlacement
import dev.sebesta.dastlauncher.data.backup.ProfileKind as BackupProfileKind
import dev.sebesta.dastlauncher.data.backup.WidgetPlacement as BackupWidgetPlacement
import dev.sebesta.dastlauncher.data.backup.WidgetSurface as BackupWidgetSurface

internal fun WidgetPlacement.toStoredWidget(): StoredWidget = StoredWidget(
    providerPackage = provider.packageName,
    providerClass = provider.className,
    profile = profileKind.toStoredProfile(),
    profileSerial = profileSerial ?: UNKNOWN_PROFILE_SERIAL,
    appWidgetId = appWidgetId,
    layout = toBackupLayout(),
)

internal fun WidgetPlacement.toBackupPlacement(): BackupWidgetPlacement? {
    val kind = profileKind.toBackupKind() ?: return null
    return BackupWidgetPlacement(provider.packageName, provider.className, kind, toBackupLayout())
}

private const val UNKNOWN_PROFILE_SERIAL: Long = 0L

private fun WidgetPlacement.toBackupLayout(): WidgetLayout = WidgetLayout(
    surface = surface.toBackupSurface(),
    hostAppKey = hostAppKey,
    stackId = stackId,
    stackOrder = stackOrder,
    heightDp = heightDp,
    savedLabel = savedLabel,
    fullWidth = fullWidth,
    sortOrder = sortOrder,
    fillsScreen = fillsScreen,
    replacesClock = replacesClock,
)

private fun WidgetProfileKind.toBackupKind(): BackupProfileKind? = when (this) {
    WidgetProfileKind.Personal -> BackupProfileKind.PERSONAL
    WidgetProfileKind.Work -> BackupProfileKind.WORK
    WidgetProfileKind.PrivateSpace -> null
}

private fun WidgetProfileKind.toStoredProfile(): StoredProfile = when (this) {
    WidgetProfileKind.Personal -> StoredProfile.PERSONAL
    WidgetProfileKind.Work -> StoredProfile.WORK
    WidgetProfileKind.PrivateSpace -> StoredProfile.PRIVATE
}

private fun WidgetSurface.toBackupSurface(): BackupWidgetSurface = when (this) {
    WidgetSurface.HomeInline -> BackupWidgetSurface.HOME_INLINE
    WidgetSurface.WidgetPage -> BackupWidgetSurface.WIDGET_PAGE
    WidgetSurface.AppSheet -> BackupWidgetSurface.APP_SHEET
}
