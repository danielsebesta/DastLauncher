package dev.sebesta.dastlauncher.data.backup

enum class InstallOrigin(val discardsStoredData: Boolean) {
    FRESH(false),
    LOCAL(false),
    TRANSFERRED(true),
}
