package dev.sebesta.dastlauncher.core.model

fun resolveModeEntries(entries: List<AppEntry>, wanted: List<ModeEntry>): List<AppEntry> {
    val visible = entries.filter { it.profileKind != ProfileKind.Private }
    val resolved = LinkedHashMap<Any, AppEntry>()
    wanted.forEach { modeEntry ->
        val exact = visible.firstOrNull { it.matchesModeEntry(modeEntry) }
        val entry = exact ?: renamedEntryOf(visible, modeEntry)
        if (entry != null) resolved.putIfAbsent(entry.id, entry)
    }
    return resolved.values.toList()
}

private fun renamedEntryOf(entries: List<AppEntry>, modeEntry: ModeEntry): AppEntry? {
    if (modeEntry.profileKind == ProfileKind.Private) return null
    val samePackage = entries.filter { entry ->
        entry.id.packageName == modeEntry.packageName &&
            entry.matchesProfileKind(modeEntry.profileKind)
    }
    return samePackage.singleOrNull()
}

private fun AppEntry.matchesProfileKind(kind: ProfileKind): Boolean = when (kind) {
    ProfileKind.Personal -> profileKind == ProfileKind.Personal

    ProfileKind.Work, ProfileKind.Clone ->
        profileKind == ProfileKind.Work || profileKind == ProfileKind.Clone

    ProfileKind.Private -> false
}
