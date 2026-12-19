package dev.sebesta.dastlauncher.data.apps

import android.graphics.drawable.Drawable
import dev.sebesta.dastlauncher.core.model.AppProfile
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.library.ShortcutKey
import kotlinx.coroutines.flow.Flow

/**
 * One stored shortcut (a favourite, a folder member or a listed PWA) as the system answers for it now.
 *
 * The identity is the stored [key] alone: package, the app's shortcut id and the stored profile kind. There is
 * deliberately no launcher activity in it. A browser's PWA shortcut is published for the browser package, not
 * for the activity a row would launch, so resolving through an entry's activity (as [AppShortcuts.read] does
 * for the App sheet) misses it. [activityName] is only what the system reports back, for finding the owning
 * entry; it is never part of the identity and may be null.
 *
 * @property label the system's label, cleaned like an app label; the package name when the shortcut is gone
 *   or cannot be asked about, so a row always has something to draw and to file under.
 * @property ownerLabel the owning app's name ("Chrome"), or null when the package has no launcher activity
 *   left in the profile.
 * @property profileKind the profile the shortcut was actually found in. The store keeps a clone profile as
 *   work, so this can be [ProfileKind.Clone] for a key stored as work.
 * @property profileSerial the serial of that profile, or null when no candidate profile answered.
 */
data class ResolvedShortcut(
    val key: ShortcutKey,
    val label: String,
    val ownerLabel: String?,
    val activityName: String?,
    val profileKind: ProfileKind,
    val profileSerial: Long?,
    val state: State,
) {
    sealed interface State {
        /** The shortcut exists and can be started. */
        data object Ready : State

        /** The app turned it off (app-popup rule 16). The row stays, dimmed; a tap shows [message]. */
        data class Disabled(val message: String?) : State

        /** The owning app is there but no longer publishes this id. The row stays, dimmed. */
        data object Missing : State

        /** The owning package is gone from the profile: a tombstone, kept stored, drawn nowhere. */
        data object OwnerMissing : State

        /**
         * The system would not answer: no home role, or the profile is locked or paused. Nothing is known
         * to be gone, so the row stays with its stored name and a tap explains (app-popup rule 50).
         */
        data object Unavailable : State
    }

    val isStartable: Boolean get() = state == State.Ready
}

/** What starting a stored shortcut did, so the caller can pick the snackbar and nothing else. */
sealed interface ShortcutStartResult {
    data object Started : ShortcutStartResult

    /** Disabled by its app; [message] is the app's own words when it gave any (rule 16). */
    data class Disabled(val message: String?) : ShortcutStartResult

    /** Gone, or its owner is gone. */
    data object Missing : ShortcutStartResult

    /** No home role, or the profile is locked or paused (rule 50). */
    data object Refused : ShortcutStartResult
}

/**
 * Resolves, draws and starts stored shortcuts by package, id and profile, with no activity filter.
 *
 * Reading needs the home role; without it, or in a locked profile, [resolve] answers
 * [ResolvedShortcut.State.Unavailable] instead of throwing, and [start] answers
 * [ShortcutStartResult.Refused]. Private Space shortcuts are never stored, so a private key is refused
 * before the system is asked.
 */
interface ShortcutResolver {
    /**
     * Emits the package names whose shortcuts changed, after the cache for them was dropped. A collector
     * re-resolves the keys it shows; it never has to guess whether a cached answer is still true.
     */
    val changes: Flow<String>

    /**
     * The current answer for every key in [keys], keyed by the stored key. [profiles] is the index's
     * profile list: a key stored as work is looked for in the work profile first and then in clone
     * profiles, because the store cannot tell them apart. Reads off the main thread; answers are cached
     * in memory until [changes] names their package.
     */
    suspend fun resolve(keys: Collection<ShortcutKey>, profiles: List<AppProfile>): Map<ShortcutKey, ResolvedShortcut>

    /**
     * The shortcut's icon at [densityDpi], unbadged (the row draws its own profile badge), or null when
     * there is none to draw and the row falls back to its letter plate. The drawable as the system
     * gives it: themed normalisation is the caller's, through the glyph extraction apps get, and a
     * colour icon must not be tinted as if it were monochrome.
     */
    suspend fun icon(key: ShortcutKey, profiles: List<AppProfile>, densityDpi: Int): Drawable?

    /**
     * Starts the shortcut, animating from [sourceBounds] when given. A disabled shortcut is not handed to
     * the system at all: the answer is [ShortcutStartResult.Disabled] with the app's message.
     */
    suspend fun start(
        key: ShortcutKey,
        profiles: List<AppProfile>,
        sourceBounds: SourceBounds? = null,
    ): ShortcutStartResult

    /** Drops every cached answer, for example after the system language changed. */
    fun invalidateAll()
}
