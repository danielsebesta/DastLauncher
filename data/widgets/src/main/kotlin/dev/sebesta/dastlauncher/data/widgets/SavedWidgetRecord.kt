package dev.sebesta.dastlauncher.data.widgets

/**
 * A placement saved by provider and size.
 * Backup embeds these fields and never a device widget id, a profile serial, or a pending-config flag.
 */
data class SavedWidgetRecord(
    val provider: WidgetProviderIdentity,
    val profileKind: WidgetProfileKind,
    val surface: WidgetSurface,
    val hostAppKey: String?,
    val stackId: String?,
    val stackOrder: Int?,
    val heightDp: Int,
    val savedLabel: String,
    /** When true the widget covers the screen until the user leaves. A file without the field reads as false. */
    val fillsScreen: Boolean = false,
) {
    init {
        require(heightDp > 0)
        require(savedLabel.isNotBlank())
        require(hostAppKey == null || hostAppKey.isNotBlank())
        if (stackId == null) {
            require(stackOrder == null)
        } else {
            require(stackId.isNotBlank())
            require(stackOrder != null && stackOrder >= 0)
        }
        if (surface == WidgetSurface.AppSheet) {
            require(stackId == null)
        } else {
            require(hostAppKey == null)
        }
    }

    /** Null for Private Space, which is never written to Room or to a backup. */
    fun persistable(): SavedWidgetRecord? = if (profileKind == WidgetProfileKind.PrivateSpace) null else this

    /**
     * Work placements restore only when this device has a work profile.
     * The caller maps that placement onto the current work profile; the record has no profile serial.
     * Private Space is never restored.
     */
    fun forRestore(workProfileAvailable: Boolean): SavedWidgetRecord? = when (profileKind) {
        WidgetProfileKind.Personal -> this
        WidgetProfileKind.Work -> if (workProfileAvailable) this else null
        WidgetProfileKind.PrivateSpace -> null
    }
}
