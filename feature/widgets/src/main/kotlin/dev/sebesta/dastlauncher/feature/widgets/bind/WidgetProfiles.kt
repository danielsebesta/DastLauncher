package dev.sebesta.dastlauncher.feature.widgets.bind

import android.os.UserHandle
import dev.sebesta.dastlauncher.data.widgets.WidgetProfileKind

internal interface WidgetProfiles {
    fun hostable(): List<UserHandle>

    fun kindOf(profile: UserHandle): WidgetProfileKind

    fun serialOf(profile: UserHandle): Long?
}
