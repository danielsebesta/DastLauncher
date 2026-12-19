package dev.sebesta.dastlauncher.data.apps

import dev.sebesta.dastlauncher.core.common.IoDispatcher
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.AppIndexStatus
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.homerole.HomeRoleRepository
import dev.sebesta.dastlauncher.data.icons.AppIconLoader
import dev.sebesta.dastlauncher.data.library.LaunchHistory
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
@Suppress("TooManyFunctions", "LongParameterList")
internal class PlatformAppIndexRepository(
    private val platform: AppPlatform,
    homeApp: Flow<Boolean>,
    private val launchMarks: LaunchMarkStore,
    private val clock: WallClock,
    private val iconLoader: AppIconLoader,
    private val customisations: Flow<AppCustomisation>,
    private val scope: CoroutineScope,
    private val io: CoroutineDispatcher,
    private val launchHistory: LaunchHistory,
    private val hideWhenLocked: Flow<Boolean> = flowOf(false),
    private val snapshotStore: AppCatalogSnapshotStore = AppCatalogSnapshotStore.NoOp,
) : AppIndexRepository {
    @Inject
    constructor(
        platform: AppPlatform,
        homeRole: HomeRoleRepository,
        launchMarks: LaunchMarkStore,
        clock: WallClock,
        iconLoader: AppIconLoader,
        customisation: Flow<AppCustomisation>,
        @AppsScope scope: CoroutineScope,
        @IoDispatcher io: CoroutineDispatcher,
        launchHistory: LaunchHistory,
        hidePreference: PrivateSpaceHidePreference,
        snapshotStore: AppCatalogSnapshotStore,
    ) : this(
        platform,
        homeRole.isHomeApp,
        launchMarks,
        clock,
        iconLoader,
        customisation,
        scope,
        io,
        launchHistory,
        hidePreference.hideWhenLocked,
        snapshotStore,
    )

    private sealed interface Command {
        data object LoadCachedSnapshot : Command

        data object Snapshot : Command

        data class Packages(val profileSerial: Long, val packageNames: List<String>) : Command

        data class LoadingProgress(val profileSerial: Long, val packageName: String, val progress: Float) : Command

        data class HomeApp(val isHomeApp: Boolean) : Command

        data class Launched(val id: AppEntryId) : Command

        data class ProfileUnavailable(val profileSerial: Long?) : Command

        data class Customisation(val value: AppCustomisation) : Command

        data object Publish : Command

        data object ColdStartTimedOut : Command
    }

    private val commands = Channel<Command>(Channel.UNLIMITED)
    private val snapshotQueued = AtomicBoolean(false)
    private val state = MutableStateFlow(AppIndex.Loading)
    private val changes = MutableSharedFlow<PackageChange>(extraBufferCapacity = PACKAGE_CHANGE_BUFFER)
    private val reader = SnapshotReader(platform)

    private var known = IndexState()
    private var customisation = AppCustomisation()
    private var isHomeApp = false
    private var isLoaded = false
    private var privateUnlockedSerial: Long? = null

    @Volatile
    private var hidePrivateWhenLocked: Boolean = false
    private var coldStartTimedOut = false
    private var collation: LabelCollation? = null
    private var cachedIndex: AppIndex? = null
    private var failedSnapshots = 0
    private var retry: Job? = null
    private var newTagExpiry: Job? = null

    override val index: StateFlow<AppIndex> = state.asStateFlow()

    override val firstRunAtMillis: Long
        get() = launchMarks.marks.value.firstRunAt

    override val packageChanges: Flow<PackageChange> = changes

    init {
        scope.launch { for (command in commands) handle(command) }
        scope.launch { platform.events().collect(::onPlatformEvent) }
        scope.launch { homeApp.distinctUntilChanged().collect { commands.send(Command.HomeApp(it)) } }
        scope.launch { launchMarks.marks.collect { commands.send(Command.Publish) } }
        scope.launch { customisations.collect { commands.send(Command.Customisation(it)) } }
        scope.launch {
            hideWhenLocked.collect {
                hidePrivateWhenLocked = it
                commands.send(Command.Publish)
            }
        }
        scope.launch {
            delay(COLD_START_TIMEOUT_MS)
            commands.send(Command.ColdStartTimedOut)
        }
        commands.trySend(Command.LoadCachedSnapshot)
        requestSnapshot()
    }

    override fun refresh() = requestSnapshot()

    override fun recheckPackage(packageName: String, profileSerial: Long) {
        commands.trySend(Command.Packages(profileSerial, listOf(packageName)))
    }

    override fun markLaunched(id: AppEntryId) {
        commands.trySend(Command.Launched(id))
    }

    override suspend fun setProfilePaused(profileSerial: Long, paused: Boolean): ProfilePauseResult {
        try {
            withContext(io) { platform.requestQuietMode(profileSerial, paused) }
        } catch (ignored: SecurityException) {
            return ProfilePauseResult.NotHomeApp
        } catch (e: CancellationException) {
            throw e
        } catch (ignored: Exception) {
            return ProfilePauseResult.Failed
        }
        if (paused) commands.trySend(Command.ProfileUnavailable(profileSerial))
        return ProfilePauseResult.Requested
    }

    private fun onPlatformEvent(event: PlatformEvent) {
        when (event) {
            PlatformEvent.Listening, PlatformEvent.ProfilesChanged, PlatformEvent.LocaleChanged -> requestSnapshot()

            is PlatformEvent.PackagesChanged ->
                commands.trySend(Command.Packages(event.profileSerial, event.packageNames))

            is PlatformEvent.LoadingProgressChanged ->
                commands.trySend(Command.LoadingProgress(event.profileSerial, event.packageName, event.progress))

            is PlatformEvent.ProfileUnavailable -> commands.trySend(Command.ProfileUnavailable(event.profileSerial))
        }
    }

    private fun requestSnapshot() {
        if (snapshotQueued.compareAndSet(false, true)) commands.trySend(Command.Snapshot)
    }

    private suspend fun handle(command: Command) {
        when (command) {
            Command.LoadCachedSnapshot -> loadCachedSnapshot()

            Command.Snapshot -> {
                snapshotQueued.set(false)
                snapshot()
            }

            is Command.Packages -> readPackages(command.profileSerial, command.packageNames)

            is Command.LoadingProgress -> {
                known = known.withLoadingProgress(command.profileSerial, command.packageName, command.progress)
                publish()
            }

            is Command.HomeApp -> if (command.isHomeApp != isHomeApp) {
                isHomeApp = command.isHomeApp
                if (!isHomeApp) known = known.withoutPrivateProfile()
                snapshot()
            }

            is Command.Launched -> recordLaunch(command.id)

            is Command.ProfileUnavailable -> evictUnavailableProfile(command.profileSerial)

            is Command.Customisation -> {
                customisation = command.value
                publish()
            }

            Command.Publish -> publish()

            Command.ColdStartTimedOut -> {
                coldStartTimedOut = true
                publish()
            }
        }
    }

    private suspend fun loadCachedSnapshot() {
        if (isLoaded) return
        val cached = withContext(io) { snapshotStore.read() } ?: return
        val locales = attempt { withContext(io) { platform.locales() } }
        val localeMatches = locales == null || cached.localeTags == locales.map { it.toLanguageTag() }
        val packageMatches = cached.ownPackageName.isEmpty() || cached.ownPackageName == platform.ownPackageName
        if (!localeMatches || !packageMatches) {
            withContext(io) { snapshotStore.invalidate() }
            return
        }
        cachedIndex = cached.toAppIndex(isHomeApp, platform.supportsPrivateSpace)
        publish()
    }

    private suspend fun snapshot() {
        val read = attempt { withContext(io) { reader.readAll(known, isHomeApp, collation) } }
        if (read == null) {
            scheduleRetry()
            publish()
        } else {
            retry?.cancel()
            failedSnapshots = 0
            collation = read.collation
            known = read.state
            cachedIndex = null
            isLoaded = true
            launchHistory.pruneTo(presentKeys(read.state))
            val published = publish()
            persistSnapshot(published, read.collation)
        }
    }

    private suspend fun readPackages(profileSerial: Long, packageNames: List<String>) {
        val profile = known.profile(profileSerial)
        if (profile == null) {
            attempt { withContext(io) { snapshotStore.invalidate() } }
            requestSnapshot()
            return
        }
        if (profile.kind == ProfileKind.Private && profile.isQuietModeEnabled) return
        attempt { withContext(io) { snapshotStore.invalidate() } }
        val current = known.activitiesOf(profileSerial)
        val read = attempt { withContext(io) { reader.readPackages(profile, packageNames, current) } }
        if (read == null) {
            requestSnapshot()
        } else {
            known = known.withActivities(profileSerial, read)
            val published = publish()
            packageNames.forEach { changes.tryEmit(PackageChange(profileSerial, it)) }
            forgetRemovedPackages(profile, packageNames)
            collation?.let { activeCollation -> persistSnapshot(published, activeCollation) }
        }
    }

    private suspend fun persistSnapshot(index: AppIndex, activeCollation: LabelCollation) {
        if (index.status != AppIndexStatus.Ready) return
        val snapshot = AppCatalogSnapshot.fromIndex(index, activeCollation, platform.ownPackageName)
        attempt { withContext(io) { snapshotStore.write(snapshot) } }
    }

    private suspend fun recordLaunch(id: AppEntryId) {
        val kind = known.profile(id.profileSerial)?.kind ?: return
        if (kind == ProfileKind.Private) return
        known.activity(id)?.let { launchMarks.recordLaunch(id, it.firstInstallTime) }
        if (id.packageName == platform.ownPackageName) return
        launchHistoryKey(id, kind)?.let { launchHistory.recordLaunch(it) }
    }

    private suspend fun forgetRemovedPackages(profile: PlatformProfile, packageNames: List<String>) {
        val libraryProfile = profile.kind.toLibraryProfileKind() ?: return
        val listed = known.activitiesOf(profile.serial).mapTo(mutableSetOf()) { it.packageName }
        packageNames.filterNot { it in listed }.forEach { launchHistory.forgetPackage(it, libraryProfile) }
    }

    private fun presentKeys(state: IndexState) =
        state.profiles
            .filter { it.kind != ProfileKind.Private }
            .flatMap { profile ->
                state.activitiesOf(profile.serial).mapNotNull { activity ->
                    launchHistoryKey(
                        AppEntryId(activity.packageName, activity.activityName, profile.serial),
                        profile.kind,
                    )
                }
            }

    private fun evictUnavailableProfile(serial: Long?) {
        val profile = serial?.let(known::profile) ?: known.profiles.firstOrNull { it.kind == ProfileKind.Private }
        if (profile?.kind == ProfileKind.Private) {
            known = known.withLockedProfile(profile.serial)
            publish()
        }
        requestSnapshot()
    }

    private fun publish(): AppIndex {
        if (!isHomeApp || !platform.supportsPrivateSpace) {
            known = known.withoutPrivateProfile()
        }
        val collation = collation
        val index = if (!isLoaded || collation == null) {
            cachedIndex?.copy(
                canPauseProfiles = isHomeApp,
                isPrivateSpaceEntryAvailable = platform.supportsPrivateSpace && isHomeApp,
            ) ?: AppIndex.Loading.copy(
                status = if (coldStartTimedOut) AppIndexStatus.Unavailable else AppIndexStatus.Loading,
            )
        } else {
            AppIndexBuilder(
                collation,
                launchMarks.marks.value,
                clock.now(),
                platform.ownPackageName,
                platform.supportsPrivateSpace,
            ).build(known.profiles, known.activities, isHomeApp, customisation, hidePrivateWhenLocked)
        }
        val unlockedSerial = index.privateSpace?.takeUnless { it.isLocked }?.serial
        val forgottenSerial = privateUnlockedSerial
        if (forgottenSerial != null && forgottenSerial != unlockedSerial) {
            iconLoader.invalidateProfile(forgottenSerial)
        }
        privateUnlockedSerial = unlockedSerial
        iconLoader.setPrivateProfileSerial(index.privateSpace?.serial)
        state.value = index
        scheduleNewTagExpiry()
        return index
    }

    private fun scheduleRetry() {
        if (retry?.isActive == true) return
        val wait = RETRY_DELAYS_MS.getOrElse(failedSnapshots) { RETRY_INTERVAL_MS }
        failedSnapshots++
        retry = scope.launch {
            delay(wait)
            requestSnapshot()
        }
    }

    private fun scheduleNewTagExpiry() {
        val now = clock.now()
        val expiry = known.nextNewTagExpiry(launchMarks.marks.value, now)
        newTagExpiry?.cancel()
        newTagExpiry = expiry?.let {
            scope.launch {
                delay((it - now).coerceAtLeast(0))
                commands.send(Command.Publish)
            }
        }
    }

    private companion object {
        const val COLD_START_TIMEOUT_MS = 10_000L
        const val PACKAGE_CHANGE_BUFFER = 64
        val RETRY_DELAYS_MS = longArrayOf(500, 1_000, 2_000, 4_000, 8_000)
        const val RETRY_INTERVAL_MS = 30_000L
    }
}
