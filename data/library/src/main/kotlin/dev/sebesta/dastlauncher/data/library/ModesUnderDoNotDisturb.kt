package dev.sebesta.dastlauncher.data.library

import dev.sebesta.dastlauncher.core.model.LauncherMode
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

data class ModesUnderDoNotDisturb(
    val modes: List<LauncherMode>,
    val doNotDisturbOn: Boolean,
)

@OptIn(ExperimentalCoroutinesApi::class)
fun Flow<List<LauncherMode>>.withDoNotDisturb(doNotDisturbOn: Flow<Boolean>): Flow<ModesUnderDoNotDisturb> =
    flatMapLatest { modes ->
        if (modes.any { it.followsDoNotDisturb }) {
            doNotDisturbOn.map { on -> ModesUnderDoNotDisturb(modes, on) }
        } else {
            flowOf(ModesUnderDoNotDisturb(modes, doNotDisturbOn = false))
        }
    }
