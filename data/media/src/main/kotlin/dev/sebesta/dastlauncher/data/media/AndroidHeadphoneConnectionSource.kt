package dev.sebesta.dastlauncher.data.media

import android.content.Context
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Handler
import android.os.Looper
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

internal class AndroidHeadphoneConnectionSource @Inject constructor(
    @ApplicationContext context: Context,
) : HeadphoneConnectionSource {
    private val audioManager = context.getSystemService(AudioManager::class.java)
    private val handler = Handler(Looper.getMainLooper())
    private var callback: AudioDeviceCallback? = null
    private var nextId = 0L

    override fun start(onConnection: (HeadphoneConnection?) -> Unit) {
        stop()
        val listener = object : AudioDeviceCallback() {
            override fun onAudioDevicesAdded(added: Array<out AudioDeviceInfo>) {
                val kind = added.firstNotNullOfOrNull { headphoneKindOf(it.type) } ?: return
                onConnection(HeadphoneConnection(id = ++nextId, kind = kind))
            }

            override fun onAudioDevicesRemoved(removed: Array<out AudioDeviceInfo>) {
                val anyHeadphonesRemoved = removed.any { headphoneKindOf(it.type) != null }
                if (!anyHeadphonesRemoved) return
                val stillConnected = audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS).any {
                    headphoneKindOf(it.type) != null
                }
                if (!stillConnected) onConnection(null)
            }
        }
        callback = listener
        audioManager.registerAudioDeviceCallback(listener, handler)
    }

    override fun stop() {
        callback?.let { audioManager.unregisterAudioDeviceCallback(it) }
        callback = null
    }
}

internal fun headphoneKindOf(deviceType: Int): HeadphoneKind? =
    when (deviceType) {
        AudioDeviceInfo.TYPE_WIRED_HEADPHONES,
        AudioDeviceInfo.TYPE_WIRED_HEADSET,
        AudioDeviceInfo.TYPE_USB_HEADSET,
        -> HeadphoneKind.Wired

        AudioDeviceInfo.TYPE_BLUETOOTH_A2DP,
        AudioDeviceInfo.TYPE_BLE_HEADSET,
        -> HeadphoneKind.Bluetooth

        else -> null
    }
