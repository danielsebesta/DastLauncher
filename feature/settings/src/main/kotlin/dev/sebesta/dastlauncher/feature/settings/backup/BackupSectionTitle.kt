package dev.sebesta.dastlauncher.feature.settings.backup

import androidx.annotation.StringRes
import dev.sebesta.dastlauncher.data.backup.BackupSection
import dev.sebesta.dastlauncher.feature.settings.R

/** The name a section shows. The codec's own label is English and stays out of the page (hard rule: strings). */
@StringRes
internal fun BackupSection.title(): Int = when (this) {
    BackupSection.SETTINGS -> R.string.backup_section_settings
    BackupSection.FAVOURITES_AND_FOLDERS -> R.string.backup_section_favourites
    BackupSection.RENAMES -> R.string.backup_section_renames
    BackupSection.HIDDEN_APPS -> R.string.backup_section_hidden
    BackupSection.POPUP_CONTENT -> R.string.backup_section_popup_content
    BackupSection.ICON_CHOICES -> R.string.backup_section_icons
    BackupSection.WIDGETS -> R.string.backup_section_widgets
    BackupSection.USAGE_HISTORY -> R.string.backup_section_usage
    BackupSection.LISTED_SHORTCUTS -> R.string.backup_section_listed_shortcuts
    BackupSection.MODES -> R.string.backup_section_modes
}
