package dev.sebesta.dastlauncher.data.apps

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject
import javax.inject.Singleton

interface PrivateSpaceHidePreference {
    val hideWhenLocked: Flow<Boolean>
}

@Singleton
internal class DefaultPrivateSpaceHidePreference @Inject constructor() : PrivateSpaceHidePreference {
    override val hideWhenLocked: Flow<Boolean> = flowOf(false)
}
