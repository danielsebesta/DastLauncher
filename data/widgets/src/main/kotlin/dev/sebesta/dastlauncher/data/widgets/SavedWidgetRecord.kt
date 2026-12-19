package dev.sebesta.dastlauncher.data.widgets

data class SavedWidgetRecord(
    val provider: WidgetProviderIdentity,
    val profileKind: WidgetProfileKind,
    val surface: WidgetSurface,
    val hostAppKey: String?,
    val stackId: String?,
    val stackOrder: Int?,
    val heightDp: Int,
    val savedLabel: String,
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

    fun persistable(): SavedWidgetRecord? = if (profileKind == WidgetProfileKind.PrivateSpace) null else this

    fun forRestore(workProfileAvailable: Boolean): SavedWidgetRecord? = when (profileKind) {
        WidgetProfileKind.Personal -> this
        WidgetProfileKind.Work -> if (workProfileAvailable) this else null
        WidgetProfileKind.PrivateSpace -> null
    }
}
