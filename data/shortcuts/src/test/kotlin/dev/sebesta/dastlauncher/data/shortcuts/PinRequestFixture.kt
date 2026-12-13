package dev.sebesta.dastlauncher.data.shortcuts

import dev.sebesta.dastlauncher.data.widgets.WidgetPinDestination

internal object PinRequestFixture {
    val shortcut = PinRequest(
        kind = PinRequestKind.Shortcut,
        packageName = "com.example.browser",
        itemId = "pin-home",
        profileKind = PinProfileKind.Personal,
        profileSerial = 0L,
        label = "Example site",
        requestingAppLabel = "Browser",
    )

    val workShortcut = shortcut.copy(profileKind = PinProfileKind.Work, profileSerial = 10L)

    val privateShortcut = shortcut.copy(profileKind = PinProfileKind.Private, profileSerial = 20L)

    val widget = PinRequest(
        kind = PinRequestKind.AppWidget,
        packageName = "com.example.weather",
        itemId = "com.example.weather.WeatherProvider",
        profileKind = PinProfileKind.Personal,
        profileSerial = 0L,
        label = "Weather",
        requestingAppLabel = "Weather",
    )

    fun receive(
        request: PinRequest = shortcut,
        stillValid: Boolean = true,
        alreadyPinned: Boolean = false,
        defaultWidgetDestination: WidgetPinDestination? = WidgetPinDestination.WidgetPage,
    ): PinRequestEvent.Received = PinRequestEvent.Received(
        request = request,
        stillValid = stillValid,
        alreadyPinned = alreadyPinned,
        defaultWidgetDestination = defaultWidgetDestination,
    )
}
