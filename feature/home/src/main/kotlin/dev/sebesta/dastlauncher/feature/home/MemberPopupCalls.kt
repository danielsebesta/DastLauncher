package dev.sebesta.dastlauncher.feature.home

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.data.apps.SourceBounds

internal class MemberPopupCalls(
    val open: (app: AppEntry, row: SourceBounds) -> Unit = { _, _ -> },
    val fold: () -> Unit = {},
)
