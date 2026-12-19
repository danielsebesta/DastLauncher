package dev.sebesta.dastlauncher.core.model

data class AppEntry(
    val id: AppEntryId,
    val label: String,
    val profileKind: ProfileKind,
    val section: String,
    val systemLabel: String = label,
    val hiddenLevel: HiddenLevel = HiddenLevel.Shown,
    val isSuspended: Boolean = false,
    val isArchived: Boolean = false,
    val loadingPercent: Int? = null,
    val isProfilePaused: Boolean = false,
    val isNew: Boolean = false,
    val isSystemApp: Boolean = false,
    val isUpdatedSystemApp: Boolean = false,
    val isSelf: Boolean = false,
    val firstInstallTimeMillis: Long = 0,
) {
    val canBeUninstalled: Boolean
        get() = !isSystemApp || isUpdatedSystemApp

    override fun toString(): String = if (profileKind == ProfileKind.Private) {
        "AppEntry(profileKind=$profileKind, count=1)"
    } else {
        "AppEntry(profileKind=$profileKind, isSuspended=$isSuspended, isArchived=$isArchived, " +
            "isProfilePaused=$isProfilePaused, isNew=$isNew, isSystemApp=$isSystemApp, " +
            "isUpdatedSystemApp=$isUpdatedSystemApp, isSelf=$isSelf)"
    }
}
