package dev.sebesta.dastlauncher.data.apps

import android.graphics.drawable.Drawable
import dev.sebesta.dastlauncher.core.model.AppProfile
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.library.ShortcutKey
import kotlinx.coroutines.flow.Flow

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
        data object Ready : State

        data class Disabled(val message: String?) : State

        data object Missing : State

        data object OwnerMissing : State

        data object Unavailable : State
    }

    val isStartable: Boolean get() = state == State.Ready
}

sealed interface ShortcutStartResult {
    data object Started : ShortcutStartResult

    data class Disabled(val message: String?) : ShortcutStartResult

    data object Missing : ShortcutStartResult

    data object Refused : ShortcutStartResult
}

interface ShortcutResolver {
    val changes: Flow<String>

    suspend fun resolve(keys: Collection<ShortcutKey>, profiles: List<AppProfile>): Map<ShortcutKey, ResolvedShortcut>

    suspend fun icon(key: ShortcutKey, profiles: List<AppProfile>, densityDpi: Int): Drawable?

    suspend fun start(
        key: ShortcutKey,
        profiles: List<AppProfile>,
        sourceBounds: SourceBounds? = null,
    ): ShortcutStartResult

    fun invalidateAll()
}
