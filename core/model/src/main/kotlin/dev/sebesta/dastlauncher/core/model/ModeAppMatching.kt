package dev.sebesta.dastlauncher.core.model

fun AppEntry.toModeEntryOrNull(): ModeEntry? =
    if (profileKind == ProfileKind.Private) {
        null
    } else {
        ModeEntry(
            packageName = id.packageName,
            activityName = id.activityName,
            profileKind = if (profileKind == ProfileKind.Clone) ProfileKind.Work else profileKind,
        )
    }

fun AppEntry.matchesModeEntry(modeEntry: ModeEntry): Boolean {
    if (profileKind == ProfileKind.Private || modeEntry.profileKind == ProfileKind.Private) return false
    if (id.packageName != modeEntry.packageName || id.activityName != modeEntry.activityName) return false
    return when (modeEntry.profileKind) {
        ProfileKind.Personal -> profileKind == ProfileKind.Personal

        ProfileKind.Work, ProfileKind.Clone ->
            profileKind == ProfileKind.Work || profileKind == ProfileKind.Clone

        ProfileKind.Private -> false
    }
}

fun modeHiddenExtra(entries: List<AppEntry>, mode: LauncherMode?): List<ModeEntry> {
    if (mode == null) return emptyList()
    val userHidden = entries
        .filter { it.hiddenLevel == HiddenLevel.Never }
        .mapNotNull { it.toModeEntryOrNull() }
    return overlayHiddenExtra(userHidden, mode)
}

fun AppEntry.isModeHidden(extra: List<ModeEntry>): Boolean =
    extra.isNotEmpty() && extra.any { matchesModeEntry(it) }
