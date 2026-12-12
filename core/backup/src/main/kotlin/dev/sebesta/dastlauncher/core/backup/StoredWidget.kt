package dev.sebesta.dastlauncher.core.backup

data class StoredWidget(
    val providerPackage: String,
    val providerClass: String,
    val profile: StoredProfile,
    val profileSerial: Long,
    val appWidgetId: Int?,
    val layout: WidgetLayout,
)
