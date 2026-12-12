package dev.sebesta.dastlauncher.core.backup

enum class InstallOrigin(val discardsStoredData: Boolean) {
    FRESH(false),
    LOCAL(false),
    TRANSFERRED(true),
}
