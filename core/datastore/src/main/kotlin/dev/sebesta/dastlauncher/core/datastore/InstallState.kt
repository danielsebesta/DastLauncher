package dev.sebesta.dastlauncher.core.datastore

enum class InstallState(
    val transferredDataFound: Boolean,
) {
    FreshInstall(transferredDataFound = false),

    Unchanged(transferredDataFound = false),

    TransferredDataDiscarded(transferredDataFound = true),

    SettingsCopyRestored(transferredDataFound = false),
}
