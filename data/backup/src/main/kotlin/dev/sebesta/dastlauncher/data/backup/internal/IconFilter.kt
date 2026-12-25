package dev.sebesta.dastlauncher.data.backup.internal

import dev.sebesta.dastlauncher.data.backup.BackupSection
import dev.sebesta.dastlauncher.data.backup.DeviceSnapshot
import dev.sebesta.dastlauncher.data.backup.IconChoice
import dev.sebesta.dastlauncher.data.backup.SkipReason

internal fun DeviceSnapshot.canRead(choice: IconChoice): Boolean {
    val notation = choice.notation ?: return choice.namesAPackIcon()
    return iconNotations.read(notation) != null
}

internal fun keptIcon(
    choice: IconChoice,
    device: DeviceSnapshot,
    index: InstalledIndex,
    draft: ImportDraft,
): IconChoice? {
    val pack = device.packOf(choice)
    if (pack.isNotBlank() && pack !in device.installedIconPacks) {
        draft.skip(BackupSection.ICON_CHOICES, SkipReason.MISSING_ICON_PACK, pack)
        return null
    }
    val appKept = keepApp(choice.app, BackupSection.ICON_CHOICES, device, index, draft, packageOnly = false)
    return if (appKept) choice else null
}

private fun DeviceSnapshot.packOf(choice: IconChoice): String {
    val notation = choice.notation?.let(iconNotations::read) ?: return choice.packPackage
    return notation.packPackage ?: choice.packPackage
}

private fun IconChoice.namesAPackIcon(): Boolean = packPackage.isNotBlank() && iconName.isNotBlank()
