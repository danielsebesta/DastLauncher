package dev.sebesta.dastlauncher.feature.glance

/**
 * The stored form of a header tap action: a stable name, with an app binding as
 * `open_app|<package>|<activity>` (package and activity names never contain `|`; an empty activity opens the
 * launcher activity). An unknown or damaged value falls back to the target's default.
 */
internal object GlanceTapActionCodec {
    fun encode(action: GlanceTapAction): String = when (action) {
        GlanceTapAction.Nothing -> "nothing"

        GlanceTapAction.OpenClockApp -> "clock_app"

        GlanceTapAction.OpenCalendar -> "calendar"

        GlanceTapAction.OpenSearch -> "search"

        GlanceTapAction.LockScreen -> "lock_screen"

        is GlanceTapAction.OpenApp ->
            listOf("open_app", action.packageName, action.activityName.orEmpty()).joinToString("|")
    }

    fun decode(raw: String?, default: GlanceTapAction): GlanceTapAction {
        val value = raw?.trim().orEmpty()
        if (value.isEmpty()) return default
        if (value.startsWith("open_app|")) return decodeOpenApp(value) ?: default
        return BY_NAME[value] ?: default
    }

    private fun decodeOpenApp(value: String): GlanceTapAction.OpenApp? {
        val parts = value.split("|")
        if (parts.size != OPEN_APP_PARTS || parts[PACKAGE_PART].isBlank()) return null
        return GlanceTapAction.OpenApp(
            packageName = parts[PACKAGE_PART],
            activityName = parts[ACTIVITY_PART].ifEmpty { null },
        )
    }

    private val BY_NAME: Map<String, GlanceTapAction> = mapOf(
        "nothing" to GlanceTapAction.Nothing,
        "clock_app" to GlanceTapAction.OpenClockApp,
        "calendar" to GlanceTapAction.OpenCalendar,
        "search" to GlanceTapAction.OpenSearch,
        "lock_screen" to GlanceTapAction.LockScreen,
    )
}

private const val OPEN_APP_PARTS: Int = 3
private const val PACKAGE_PART: Int = 1
private const val ACTIVITY_PART: Int = 2
