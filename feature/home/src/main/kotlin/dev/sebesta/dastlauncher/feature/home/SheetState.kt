package dev.sebesta.dastlauncher.feature.home

import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.apps.AppShortcut
import dev.sebesta.dastlauncher.feature.apppopup.ReplyStatus
import dev.sebesta.dastlauncher.feature.apppopup.ScreenTimeInfo

internal data class SheetState(
    val entry: AppEntryId? = null,
    val shortcuts: List<AppShortcut> = emptyList(),
    val notice: OptionsNotice? = null,
    val screenTime: ScreenTimeInfo? = null,
    val replies: Map<String, ReplyStatus> = emptyMap(),
    val performed: Map<String, String> = emptyMap(),
)
