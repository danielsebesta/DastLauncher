package dev.sebesta.dastlauncher.data.media

/**
 * Reports headphone connections as they happen. Wired (jack/USB) and Bluetooth A2DP devices both arrive through
 * `AudioManager.AudioDeviceCallback`, which needs no Bluetooth permission, so `BLUETOOTH_CONNECT` is never requested.
 * The callback receives null when the last headphone device disconnects.
 */
internal interface HeadphoneConnectionSource {
    /** Registers the listener; [onConnection] gets each new connection, or null on disconnect. */
    fun start(onConnection: (HeadphoneConnection?) -> Unit)

    /** Unregisters the listener. */
    fun stop()
}
