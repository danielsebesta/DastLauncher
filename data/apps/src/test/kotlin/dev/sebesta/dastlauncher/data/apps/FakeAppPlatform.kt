package dev.sebesta.dastlauncher.data.apps

import dev.sebesta.dastlauncher.core.model.ProfileKind
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import java.util.Locale

/** The system as a test sets it up. Like the real one, [events] starts with [PlatformEvent.Listening]. */
internal class FakeAppPlatform : AppPlatform {
    override val ownPackageName = "dev.sebesta.dastlauncher"

    override var supportsPrivateSpace = false

    var profiles = listOf(personal)
    var locales = listOf(Locale.ENGLISH)
    var failing = false
    var quietModeRequests = mutableListOf<Pair<Long, Boolean>>()
    var quietModeError: Exception? = null

    /** Runs inside every [activities] call, like a change that arrives while the system is being read. */
    var whileReading: () -> Unit = {}

    /** How many full snapshots were started. */
    var snapshotsRead = 0
        private set

    private val activitiesByProfile = mutableMapOf<Long, List<PlatformActivity>>()
    private val shared = MutableSharedFlow<PlatformEvent>(extraBufferCapacity = 64)

    fun set(profileSerial: Long, vararg activities: PlatformActivity) {
        activitiesByProfile[profileSerial] = activities.toList()
    }

    fun install(profileSerial: Long, activity: PlatformActivity) {
        activitiesByProfile[profileSerial] = activitiesByProfile[profileSerial].orEmpty() + activity
    }

    fun uninstall(profileSerial: Long, packageName: String) {
        activitiesByProfile[profileSerial] =
            activitiesByProfile[profileSerial].orEmpty().filterNot { it.packageName == packageName }
    }

    fun send(event: PlatformEvent) {
        check(shared.tryEmit(event))
    }

    override fun profiles(): List<PlatformProfile> {
        snapshotsRead++
        check(!failing) { "The system cannot be read" }
        return profiles
    }

    override fun activities(profileSerial: Long, packageName: String?): List<PlatformActivity> {
        check(!failing) { "The system cannot be read" }
        val listed = activitiesByProfile[profileSerial].orEmpty()
            .filter { packageName == null || it.packageName == packageName }
        whileReading()
        return listed
    }

    override fun locales(): List<Locale> = locales

    override fun requestQuietMode(profileSerial: Long, enabled: Boolean): Boolean {
        quietModeError?.let { throw it }
        quietModeRequests += profileSerial to enabled
        // The system confirms the quiet mode before returning, so later reads report it.
        profiles = profiles.map { if (it.serial == profileSerial) it.copy(isQuietModeEnabled = enabled) else it }
        return true
    }

    override fun events(): Flow<PlatformEvent> = flow {
        emit(PlatformEvent.Listening)
        emitAll(shared)
    }

    companion object {
        val personal = PlatformProfile(serial = 0, kind = ProfileKind.Personal, isQuietModeEnabled = false)
        val work = PlatformProfile(serial = 10, kind = ProfileKind.Work, isQuietModeEnabled = false)
        val private = PlatformProfile(serial = 11, kind = ProfileKind.Private, isQuietModeEnabled = false)

        fun activity(packageName: String, label: String = packageName, firstInstallTime: Long = 0) =
            PlatformActivity(packageName, "$packageName.Main", label, firstInstallTime)
    }
}
