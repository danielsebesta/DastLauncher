package dev.sebesta.dastlauncher.data.apps

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.pm.LauncherApps
import android.content.pm.ShortcutInfo
import android.graphics.Rect
import android.graphics.drawable.Drawable
import android.os.Handler
import android.os.Looper
import android.os.UserHandle
import android.os.UserManager
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.sebesta.dastlauncher.core.common.IoDispatcher
import dev.sebesta.dastlauncher.core.model.AppProfile
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.library.ShortcutKey
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton
import dev.sebesta.dastlauncher.data.library.ProfileKind as StoredProfileKind

/**
 * [ShortcutResolver] over `LauncherApps`, keyed by package, shortcut id and profile only.
 *
 * The query asks for pinned shortcuts as well as dynamic and manifest ones and sets no activity: a PWA
 * shortcut belongs to the browser package, and the activity filter the App sheet uses would miss it.
 * Answers, including the [ShortcutInfo] an icon is drawn from, are cached in memory per stored key and
 * dropped when the system reports the package's shortcuts or the package itself changed. Nothing is
 * written to disk: a label or an icon of a work shortcut must not outlive the profile that owns it.
 */
@Singleton
internal class LauncherAppsShortcutResolver @Inject constructor(
    @ApplicationContext context: Context,
    @IoDispatcher private val dispatcher: CoroutineDispatcher,
    private val origin: ClipRevealLaunchOrigin,
) : ShortcutResolver {
    private val launcherApps = context.getSystemService(LauncherApps::class.java)
    private val userManager = context.getSystemService(UserManager::class.java)

    private class Cached(val resolved: ResolvedShortcut, val info: ShortcutInfo?, val user: UserHandle?)

    private val cache = ConcurrentHashMap<ShortcutKey, Cached>()
    private val changed = MutableSharedFlow<String>(extraBufferCapacity = CHANGE_BUFFER)

    override val changes: Flow<String> = changed

    init {
        // Registration is cheap and the callback only drops cache entries and emits; the re-read a
        // collector then asks for runs on the IO dispatcher like every other query here.
        launcherApps.registerCallback(ShortcutCallback(), Handler(Looper.getMainLooper()))
    }

    override suspend fun resolve(
        keys: Collection<ShortcutKey>,
        profiles: List<AppProfile>,
    ): Map<ShortcutKey, ResolvedShortcut> = withContext(dispatcher) {
        keys.distinct().associateWith { key -> cached(key, profiles).resolved }
    }

    override suspend fun icon(key: ShortcutKey, profiles: List<AppProfile>, densityDpi: Int): Drawable? =
        withContext(dispatcher) {
            val info = cached(key, profiles).info ?: return@withContext null
            try {
                launcherApps.getShortcutIconDrawable(info, densityDpi)
            } catch (_: SecurityException) {
                null
            } catch (_: IllegalStateException) {
                null
            }
        }

    override suspend fun start(
        key: ShortcutKey,
        profiles: List<AppProfile>,
        sourceBounds: SourceBounds?,
    ): ShortcutStartResult = withContext(dispatcher) {
        val cached = cached(key, profiles)
        when (val state = cached.resolved.state) {
            is ResolvedShortcut.State.Disabled -> ShortcutStartResult.Disabled(state.message)
            ResolvedShortcut.State.Missing, ResolvedShortcut.State.OwnerMissing -> ShortcutStartResult.Missing
            ResolvedShortcut.State.Unavailable -> ShortcutStartResult.Refused
            ResolvedShortcut.State.Ready -> startReady(key, cached.user, sourceBounds)
        }
    }

    override fun invalidateAll() {
        cache.clear()
    }

    private fun startReady(key: ShortcutKey, user: UserHandle?, sourceBounds: SourceBounds?): ShortcutStartResult {
        if (user == null) return ShortcutStartResult.Refused
        val bounds = sourceBounds?.let { Rect(it.left, it.top, it.right, it.bottom) }
        return try {
            launcherApps.startShortcut(key.packageName, key.shortcutId, bounds, origin.options(sourceBounds), user)
            ShortcutStartResult.Started
        } catch (_: ActivityNotFoundException) {
            // It went between the resolve and the tap. Forget the answer so the row redraws as missing.
            cache.remove(key)
            changed.tryEmit(key.packageName)
            ShortcutStartResult.Missing
        } catch (_: SecurityException) {
            ShortcutStartResult.Refused
        } catch (_: IllegalStateException) {
            ShortcutStartResult.Refused
        }
    }

    private fun cached(key: ShortcutKey, profiles: List<AppProfile>): Cached =
        cache[key] ?: query(key, profiles).also { cache[key] = it }

    @Suppress("CyclomaticComplexMethod")
    private fun query(key: ShortcutKey, profiles: List<AppProfile>): Cached {
        if (key.profile == StoredProfileKind.Private || key.packageName.isBlank() || key.shortcutId.isBlank()) {
            return unavailable(key, profileKind = ProfileKind.Private, serial = null)
        }
        var sawOwner = false
        var refused = false
        for (profile in candidates(key, profiles)) {
            val user = userManager.getUserForSerialNumber(profile.serial) ?: continue
            when (val answer = queryIn(key, profile, user)) {
                is Answer.Found -> return answer.cached
                Answer.OwnerPresent -> sawOwner = true
                Answer.OwnerAbsent -> Unit
                Answer.Refused -> refused = true
            }
        }
        val first = candidates(key, profiles).firstOrNull()
        return when {
            refused -> unavailable(key, first?.kind ?: ProfileKind.Personal, first?.serial)

            sawOwner -> Cached(
                resolved = ResolvedShortcut(
                    key = key,
                    label = key.packageName,
                    ownerLabel = null,
                    activityName = null,
                    profileKind = first?.kind ?: ProfileKind.Personal,
                    profileSerial = first?.serial,
                    state = ResolvedShortcut.State.Missing,
                ),
                info = null,
                user = null,
            )

            else -> Cached(
                resolved = ResolvedShortcut(
                    key = key,
                    label = key.packageName,
                    ownerLabel = null,
                    activityName = null,
                    profileKind = first?.kind ?: ProfileKind.Personal,
                    profileSerial = first?.serial,
                    state = ResolvedShortcut.State.OwnerMissing,
                ),
                info = null,
                user = null,
            )
        }
    }

    private sealed interface Answer {
        data class Found(val cached: Cached) : Answer
        data object OwnerPresent : Answer
        data object OwnerAbsent : Answer
        data object Refused : Answer
    }

    private fun queryIn(key: ShortcutKey, profile: AppProfile, user: UserHandle): Answer {
        val query = LauncherApps.ShortcutQuery()
            .setQueryFlags(
                LauncherApps.ShortcutQuery.FLAG_MATCH_PINNED or
                    LauncherApps.ShortcutQuery.FLAG_MATCH_DYNAMIC or
                    LauncherApps.ShortcutQuery.FLAG_MATCH_MANIFEST,
            )
            .setPackage(key.packageName)
            .setShortcutIds(listOf(key.shortcutId))
        val info = try {
            launcherApps.getShortcuts(query, user)?.firstOrNull { it.id == key.shortcutId }
        } catch (_: SecurityException) {
            return Answer.Refused
        } catch (_: IllegalStateException) {
            return Answer.Refused
        }
        val activities = try {
            launcherApps.getActivityList(key.packageName, user)
        } catch (_: SecurityException) {
            return Answer.Refused
        } catch (_: IllegalStateException) {
            return Answer.Refused
        }
        if (info == null) {
            return if (activities.isEmpty()) Answer.OwnerAbsent else Answer.OwnerPresent
        }
        val ownerLabel = activities.firstOrNull { it.componentName.className == info.activity?.className }?.label
            ?: activities.firstOrNull()?.label
        val state = if (info.isEnabled) {
            ResolvedShortcut.State.Ready
        } else {
            ResolvedShortcut.State.Disabled(info.disabledMessage?.toString()?.takeIf { it.isNotBlank() })
        }
        return Answer.Found(
            Cached(
                resolved = ResolvedShortcut(
                    key = key,
                    label = displayLabel(
                        info.longLabel?.toString()?.takeIf { it.isNotBlank() }
                            ?: info.shortLabel?.toString().orEmpty(),
                        key.packageName,
                    ),
                    ownerLabel = ownerLabel?.toString()?.takeIf { it.isNotBlank() },
                    activityName = info.activity?.className,
                    profileKind = profile.kind,
                    profileSerial = profile.serial,
                    state = state,
                ),
                info = info,
                user = user,
            ),
        )
    }

    /**
     * The profiles a stored key can live in, in the order they are asked. The store keeps a clone profile
     * as work, so a work key is asked in the work profile first and then in each clone; a personal key
     * only ever lives in the personal profile.
     */
    private fun candidates(key: ShortcutKey, profiles: List<AppProfile>): List<AppProfile> = when (key.profile) {
        StoredProfileKind.Personal -> profiles.filter { it.kind == ProfileKind.Personal }

        StoredProfileKind.Work ->
            profiles.filter { it.kind == ProfileKind.Work } + profiles.filter { it.kind == ProfileKind.Clone }

        StoredProfileKind.Private -> emptyList()
    }

    private fun unavailable(key: ShortcutKey, profileKind: ProfileKind, serial: Long?): Cached = Cached(
        resolved = ResolvedShortcut(
            key = key,
            label = key.packageName,
            ownerLabel = null,
            activityName = null,
            profileKind = profileKind,
            profileSerial = serial,
            state = ResolvedShortcut.State.Unavailable,
        ),
        info = null,
        user = null,
    )

    private inner class ShortcutCallback : LauncherApps.Callback() {
        override fun onShortcutsChanged(packageName: String, shortcuts: MutableList<ShortcutInfo>, user: UserHandle) {
            forget(packageName)
        }

        // A reinstall can bring a tombstoned shortcut back, so an added package forgets like a removed one.
        override fun onPackageAdded(packageName: String, user: UserHandle) = forget(packageName)

        override fun onPackageRemoved(packageName: String, user: UserHandle) = forget(packageName)

        override fun onPackageChanged(packageName: String, user: UserHandle) = forget(packageName)

        override fun onPackagesAvailable(packageNames: Array<out String>, user: UserHandle, replacing: Boolean) {
            packageNames.forEach(::forget)
        }

        override fun onPackagesUnavailable(packageNames: Array<out String>, user: UserHandle, replacing: Boolean) {
            packageNames.forEach(::forget)
        }

        private fun forget(packageName: String) {
            // The stored profile kind cannot tell work from clone, so the whole package goes; the next
            // resolve re-reads only the keys a surface actually shows.
            cache.keys.filter { it.packageName == packageName }.forEach(cache::remove)
            changed.tryEmit(packageName)
        }
    }

    private companion object {
        const val CHANGE_BUFFER = 64
    }
}
