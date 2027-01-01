package dev.sebesta.dastlauncher.data.library

import dev.sebesta.dastlauncher.core.model.HiddenLevel

data class HiddenApp(
    val key: AppKey,
    val level: HiddenLevel,
)
