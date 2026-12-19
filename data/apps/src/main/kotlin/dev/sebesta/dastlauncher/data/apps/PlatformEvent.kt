package dev.sebesta.dastlauncher.data.apps

internal sealed interface PlatformEvent {
    data object Listening : PlatformEvent

    data object ProfilesChanged : PlatformEvent

    data object LocaleChanged : PlatformEvent

    data class ProfileUnavailable(val profileSerial: Long?) : PlatformEvent

    data class PackagesChanged(val profileSerial: Long, val packageNames: List<String>) : PlatformEvent

    data class LoadingProgressChanged(
        val profileSerial: Long,
        val packageName: String,
        val progress: Float,
    ) : PlatformEvent
}
