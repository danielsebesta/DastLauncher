package dev.sebesta.dastlauncher.data.apps

import dev.sebesta.dastlauncher.core.model.AppEntryId

/** Records every start. A start succeeds unless its profile or package was marked gone. */
internal class FakeActivityStarter : ActivityStarter {
    val starts = mutableListOf<Start>()
    var goneProfiles = emptySet<Long>()
    var goneApps = emptySet<String>()

    override fun startMainActivity(id: AppEntryId, sourceBounds: SourceBounds?): Boolean =
        record(Start.Kind.MainActivity, id, sourceBounds)

    override fun startAppDetails(id: AppEntryId, sourceBounds: SourceBounds?): Boolean =
        record(Start.Kind.AppDetails, id, sourceBounds)

    override fun startUninstall(id: AppEntryId): Boolean = record(Start.Kind.Uninstall, id, sourceBounds = null)

    private fun record(kind: Start.Kind, id: AppEntryId, sourceBounds: SourceBounds?): Boolean {
        starts += Start(kind, id, sourceBounds)
        return id.profileSerial !in goneProfiles && id.packageName !in goneApps
    }

    data class Start(val kind: Kind, val id: AppEntryId, val sourceBounds: SourceBounds?) {
        enum class Kind { MainActivity, AppDetails, Uninstall }
    }
}
