package dev.sebesta.dastlauncher.data.notifications

import android.app.Notification
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class GadgetbridgeBatteriesTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    private fun notification(title: String, text: String, channel: String = CONNECTION, bigText: String? = null) =
        Notification.Builder(context, channel)
            .setContentTitle(title)
            .setContentText(text)
            .apply { bigText?.let { setStyle(Notification.BigTextStyle().bigText(it)) } }
            .build()

    private fun read(notification: Notification, app: String = GADGETBRIDGE) =
        GadgetbridgeBatteries.of(app, notification)

    @Test
    fun `one device is named in the title`() {
        val battery = listOf(CompanionBattery(BAND, 80))

        assertEquals(battery, read(notification(BAND, "Connected: Battery 80%")))
        assertEquals(battery, read(notification(BAND, "P\u0159ipojeno: Baterie 80%")))
        assertEquals(battery, read(notification(BAND, "Connected: Battery 80%"), "$GADGETBRIDGE.nightly"))
    }

    @Test
    fun `several devices stand on their own lines`() {
        val text = listOf(
            "Huawei Band 10 (Connected: Battery 80%)",
            "Buds (left) (Connected: Battery 55%, 60%)",
            "Scale (Not connected)",
        ).joinToString("\n")

        assertEquals(
            listOf(CompanionBattery("Huawei Band 10", 80), CompanionBattery("Buds (left)", 55)),
            read(notification("3 devices connected", "short", bigText = text)),
        )
    }

    @Test
    fun `a device without a battery and other notifications say nothing`() {
        val none = emptyList<CompanionBattery>()

        assertEquals(none, read(notification("Huawei Band 10", "Connecting")))
        assertEquals(none, read(notification("Huawei Band 10", "Battery 130%")))
        assertEquals(none, read(notification("Installing", "35%", channel = "gadgetbridge transfer")))
        assertEquals(none, read(notification("Huawei Band 10", "Connected: Battery 80%"), "com.example.other"))
        assertEquals(none, read(notification("Huawei Band 10", "Connected: Battery 80%"), "${GADGETBRIDGE}fake"))
    }

    @Test
    fun `the name of the device is never printed`() {
        assertFalse("Huawei" in CompanionBattery("Huawei Band 10", 80).toString())
    }

    private companion object {
        const val BAND = "HUAWEI Band 10-1A2"
        const val GADGETBRIDGE = "nodomain.freeyourgadget.gadgetbridge"
        const val CONNECTION = "gadgetbridge connection status"
    }
}
