package dev.sebesta.dastlauncher.data.backup

enum class BackupSection(val label: String) {
    SETTINGS("Settings"),
    FAVOURITES_AND_FOLDERS("Favourites and folders"),
    RENAMES("Renames"),
    HIDDEN_APPS("Hidden apps"),
    POPUP_CONTENT("Popup content"),
    ICON_CHOICES("Icon choices"),
    WIDGETS("Widgets"),
    USAGE_HISTORY("Usage history"),
    LISTED_SHORTCUTS("Listed shortcuts"),
    MODES("Modes"),
}
