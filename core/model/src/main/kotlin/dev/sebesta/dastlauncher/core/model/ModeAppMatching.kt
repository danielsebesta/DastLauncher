package dev.sebesta.dastlauncher.core.model

/*
 * Which index apps a mode names, shared by every surface that applies the
 * mode overlay (home today, search now) so the matching rule cannot drift
 * between them. The semantics are HomeModeOverlay's, moved down unchanged:
 *
 * - Additive only: [modeHiddenExtra] is [overlayHiddenExtra] over the
 *   user's own hidden apps, so a mode can hide more, never unhide.
 * - Private Space fail-closed: a private entry is never named by a mode
 *   ([toModeEntryOrNull] is null for it), a private mode entry matches
 *   nothing, and [overlayHiddenExtra] drops private entries again through
 *   sanitised(), so even a caller that forgot sanitised() cannot surface
 *   or hide one.
 * - Work and Clone are one stored kind: a Work mode entry matches either,
 *   Personal matches only Personal. Matching is exact package + activity;
 *   a renamed launcher activity is not matched, exactly as on home.
 */

/** The mode entry naming [this] app, or null for a Private Space entry, which a mode may never name. */
fun AppEntry.toModeEntryOrNull(): ModeEntry? =
    if (profileKind == ProfileKind.Private) {
        null
    } else {
        ModeEntry(
            packageName = id.packageName,
            activityName = id.activityName,
            // Clone is stored as Work everywhere else in the library; a mode
            // entry picked from a clone profile reads back as Work too.
            profileKind = if (profileKind == ProfileKind.Clone) ProfileKind.Work else profileKind,
        )
    }

/**
 * Whether [this] app is the app [modeEntry] names. A Private entry matches
 * nothing, whatever the mode says, and a private mode entry names nothing.
 */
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

/**
 * The extra apps [mode] hides beyond the user's own hidden levels in
 * [entries], as mode entries. Additive only: nothing here can unhide a
 * user-hidden app, and with no mode nothing extra is hidden.
 *
 * Only [HiddenLevel.Never] counts as already hidden here, unlike
 * HomeModeOverlay's list-only extra: a search-only app is out of the home
 * list but still in search, so a mode naming it still hides something
 * extra, and every surface must drop it. On home the larger extra changes
 * nothing rendered (search-only apps are already absent from the list).
 */
fun modeHiddenExtra(entries: List<AppEntry>, mode: LauncherMode?): List<ModeEntry> {
    if (mode == null) return emptyList()
    val userHidden = entries
        .filter { it.hiddenLevel == HiddenLevel.Never }
        .mapNotNull { it.toModeEntryOrNull() }
    return overlayHiddenExtra(userHidden, mode)
}

/** Whether [extra] (from [modeHiddenExtra]) hides [this] app; Private Space entries are never hidden by a mode. */
fun AppEntry.isModeHidden(extra: List<ModeEntry>): Boolean =
    extra.isNotEmpty() && extra.any { matchesModeEntry(it) }
