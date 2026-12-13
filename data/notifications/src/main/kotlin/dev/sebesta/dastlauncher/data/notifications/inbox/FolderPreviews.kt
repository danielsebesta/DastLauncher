package dev.sebesta.dastlauncher.data.notifications.inbox
import dev.sebesta.dastlauncher.data.notifications.model.ProfileKind

/** Newest Home preview across a folder, prefixed with that app's name. */
internal object FolderPreviews {
    fun from(previews: List<HomePreview>, members: List<AppTarget>): HomePreview? {
        // Private Space notifications never appear in folders.
        val eligible = members.filter { it.profile.kind != ProfileKind.PRIVATE && !it.suspended }
        val byApp = eligible.associateBy { it.packageName to it.profile.id }
        val newest = previews
            .filter { (it.packageName to it.profile.id) in byApp }
            .maxWithOrNull(compareBy({ it.postedAtMillis }, { it.key }))
            ?: return null
        val label = byApp.getValue(newest.packageName to newest.profile.id).label.trim()
        val text = if (label.isEmpty()) newest.text else "$label \u00B7 ${newest.text}"
        return newest.copy(text = text)
    }
}
