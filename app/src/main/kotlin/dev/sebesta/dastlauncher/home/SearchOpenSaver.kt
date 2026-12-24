package dev.sebesta.dastlauncher.home

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import java.util.UUID

private val ThisProcess = UUID.randomUUID().toString()

internal fun searchOpenSaver(process: String = ThisProcess): Saver<MutableState<Boolean>, String> = Saver(
    save = { open -> process.takeIf { open.value } },
    restore = { savedIn -> mutableStateOf(savedIn == process) },
)
