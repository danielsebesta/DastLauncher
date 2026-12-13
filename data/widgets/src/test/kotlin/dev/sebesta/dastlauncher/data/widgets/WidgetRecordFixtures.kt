package dev.sebesta.dastlauncher.data.widgets

import org.junit.Assert.assertEquals

internal const val WEATHER_PACKAGE = "com.example.weather"
internal const val WEATHER_CLASS = "com.example.weather.WeatherWidget"
internal const val WEATHER_HEIGHT_DP = 128
internal const val STACK_ID = "morning"
internal const val STACK_ORDER = 1
internal const val HOST_APP_KEY = "com.example.notes"
internal const val VAULT_PACKAGE = "com.example.vault"
internal const val PLACED_ID = 11
internal const val ACTIVE_PENDING_ID = 12
internal const val ABANDONED_PENDING_ID = 13
internal const val UNKNOWN_HOST_ID = 14

internal val FORBIDDEN_KEYS = listOf("appWidgetId", "profileSerial", "isPendingConfig")

internal fun sample(
    profileKind: WidgetProfileKind = WidgetProfileKind.Personal,
    packageName: String = WEATHER_PACKAGE,
    surface: WidgetSurface = WidgetSurface.WidgetPage,
): SavedWidgetRecord {
    val onAppSheet = surface == WidgetSurface.AppSheet
    return SavedWidgetRecord(
        provider = WidgetProviderIdentity(packageName = packageName, className = WEATHER_CLASS),
        profileKind = profileKind,
        surface = surface,
        hostAppKey = if (onAppSheet) HOST_APP_KEY else null,
        stackId = if (onAppSheet) null else STACK_ID,
        stackOrder = if (onAppSheet) null else STACK_ORDER,
        heightDp = WEATHER_HEIGHT_DP,
        savedLabel = "Weather",
    )
}

internal fun assertRecovery(
    name: String,
    observation: WidgetObservation,
    expected: WidgetRecovery,
) {
    val decision = WidgetRecoveryDecision.from(sample(), observation)
    assertEquals(name, expected, decision.recovery)
}
