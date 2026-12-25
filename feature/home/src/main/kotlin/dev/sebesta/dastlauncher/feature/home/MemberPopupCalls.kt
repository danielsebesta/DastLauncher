package dev.sebesta.dastlauncher.feature.home

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.data.apps.SourceBounds

internal class MemberPopupCalls(
    val open: (app: AppEntry, row: SourceBounds, held: Boolean) -> Unit = { _, _, _ -> },
    val release: () -> Unit = {},
    val fold: () -> Unit = {},
)
