package dev.sebesta.dastlauncher.feature.home.ui

import dev.sebesta.dastlauncher.core.datastore.LauncherSettingsStore

internal fun restingBlockOffsetDp(compactHeight: Boolean): Int =
    if (compactHeight) 0 else LauncherSettingsStore.DEFAULT_HOME_BLOCK_OFFSET_DP

internal fun shownBlockOffsetDp(storedDp: Int, compactHeight: Boolean): Int =
    if (storedDp ==
        LauncherSettingsStore.DEFAULT_HOME_BLOCK_OFFSET_DP
    ) {
        restingBlockOffsetDp(compactHeight)
    } else {
        storedDp
    }
