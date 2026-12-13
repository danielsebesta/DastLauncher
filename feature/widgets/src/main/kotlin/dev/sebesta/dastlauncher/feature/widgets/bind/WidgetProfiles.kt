package dev.sebesta.dastlauncher.feature.widgets.bind

import android.os.UserHandle
import dev.sebesta.dastlauncher.core.widgets.WidgetProfileKind

/** Which profiles may host widgets and what kind each is. Private Space never hosts one (widgets spec rule 29). */
internal interface WidgetProfiles {
    /** The personal profile and any work or clone profile, never Private Space. */
    fun hostable(): List<UserHandle>

    fun kindOf(profile: UserHandle): WidgetProfileKind

    fun serialOf(profile: UserHandle): Long?
}
