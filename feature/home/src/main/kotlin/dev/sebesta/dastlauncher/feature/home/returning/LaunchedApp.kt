package dev.sebesta.dastlauncher.feature.home.returning

internal data class LaunchedApp(
    val packageName: String,
    val profileSerial: Long?,
    val activityName: String? = null,
) {
    fun isClosing(app: ClosingApp, hasOwnIcon: (ClosingApp) -> Boolean): Boolean = when {
        app.packageName != packageName -> false
        profileSerial != null && app.profileSerial != profileSerial -> false
        activityName == null || app.activityName == activityName -> true
        else -> !hasOwnIcon(app)
    }
}
