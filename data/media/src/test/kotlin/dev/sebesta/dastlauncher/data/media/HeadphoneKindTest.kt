package dev.sebesta.dastlauncher.data.media

import android.media.AudioDeviceInfo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class HeadphoneKindTest {
    @Test
    fun wiredTypesMapToWired() {
        assertEquals(HeadphoneKind.Wired, headphoneKindOf(AudioDeviceInfo.TYPE_WIRED_HEADPHONES))
        assertEquals(HeadphoneKind.Wired, headphoneKindOf(AudioDeviceInfo.TYPE_WIRED_HEADSET))
        assertEquals(HeadphoneKind.Wired, headphoneKindOf(AudioDeviceInfo.TYPE_USB_HEADSET))
    }

    @Test
    fun bluetoothA2dpMapsToBluetooth() {
        assertEquals(HeadphoneKind.Bluetooth, headphoneKindOf(AudioDeviceInfo.TYPE_BLUETOOTH_A2DP))
        assertEquals(HeadphoneKind.Bluetooth, headphoneKindOf(AudioDeviceInfo.TYPE_BLE_HEADSET))
    }

    @Test
    fun everythingElseIsNotHeadphones() {
        assertNull(headphoneKindOf(AudioDeviceInfo.TYPE_BUILTIN_SPEAKER))
        assertNull(headphoneKindOf(AudioDeviceInfo.TYPE_BUILTIN_MIC))
        assertNull(headphoneKindOf(AudioDeviceInfo.TYPE_BLUETOOTH_SCO))
        assertNull(headphoneKindOf(AudioDeviceInfo.TYPE_HDMI))
    }

    @Test
    fun connectionToStringCarriesNoDeviceIdentity() {
        val printed = HeadphoneConnection(id = 3, kind = HeadphoneKind.Bluetooth).toString()
        assertEquals("HeadphoneConnection(id=3, kind=Bluetooth)", printed)
    }
}
