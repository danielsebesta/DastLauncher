package dev.sebesta.dastlauncher.feature.widgets.data

import dev.sebesta.dastlauncher.data.widgets.PopupWidgetOwner
import dev.sebesta.dastlauncher.data.widgets.WidgetProfileKind
import dev.sebesta.dastlauncher.data.widgets.WidgetProviderIdentity
import dev.sebesta.dastlauncher.data.widgets.WidgetSurface

/**
 * One saved widget slot. [appWidgetId] is device-local and null once it is known to be gone. While
 * [isPendingConfig] is true the widget is still being bound or configured and is not shown.
 */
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
    /** When true this widget covers the screen and the inline slot does not also attach its host view. */
    val fillsScreen: Boolean = false,
    /** When true this widget stands in for the glance clock; the date stays below it (parity W3). */
    val replacesClock: Boolean = false,
    /** The stack this widget pages inside, or null when it stands alone. */
    val stackId: String? = null,
    /** The page order inside [stackId]; meaningless when [stackId] is null. */
    val stackOrder: Int = 0,
    /**
     * The popup this widget sits inside ([PopupWidgetOwner.key]), or null for a home placement. At most one
     * committed widget exists per owner; popup widgets never stack, fill the screen or replace the clock.
     */
    val hostAppKey: String? = null,
)
