package dev.sebesta.dastlauncher.feature.widgets.data

import dev.sebesta.dastlauncher.data.widgets.PopupWidgetOwner
import dev.sebesta.dastlauncher.data.widgets.WidgetProfileKind
import dev.sebesta.dastlauncher.data.widgets.WidgetProviderIdentity
import dev.sebesta.dastlauncher.data.widgets.WidgetSurface

data class WidgetPlacement(
    val uuid: String,
    val appWidgetId: Int?,
    val provider: WidgetProviderIdentity,
    val profileKind: WidgetProfileKind,
    val profileSerial: Long?,
    val surface: WidgetSurface,
    val heightDp: Int,
    val savedLabel: String,
    val isPendingConfig: Boolean,
    val fullWidth: Boolean = false,
    val sortOrder: Int = 0,
    val fillsScreen: Boolean = false,
    val replacesClock: Boolean = false,
    val stackId: String? = null,
    val stackOrder: Int = 0,
    val hostAppKey: String? = null,
)
