package dev.sebesta.dastlauncher.data.apps

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Android 15's own "hide private space when locked" (app index spec rule 54). Off means a locked space still
 * shows its header. On Android 16+ the system's own flag wins and this value is ignored.
 *
 * The settings module owns the stored value. This default never writes a store, so a device that has not
 * wired the setting keeps the spec's default of off and reveals nothing by persisting it.
 */
interface PrivateSpaceHidePreference {
    val hideWhenLocked: Flow<Boolean>
}

@Singleton
internal class DefaultPrivateSpaceHidePreference @Inject constructor() : PrivateSpaceHidePreference {
    override val hideWhenLocked: Flow<Boolean> = flowOf(false)
}
