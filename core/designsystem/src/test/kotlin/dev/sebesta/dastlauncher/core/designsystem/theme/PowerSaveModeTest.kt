package dev.sebesta.dastlauncher.core.designsystem.theme

import android.app.Application
import android.content.Intent
import android.os.Looper
import android.os.PowerManager
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PowerSaveModeTest {
    private val application = ApplicationProvider.getApplicationContext<Application>()
    private val shadow = shadowOf(application.getSystemService(PowerManager::class.java))

    private fun broadcastChange(powerSave: Boolean) {
        shadow.setIsPowerSaveMode(powerSave)
        application.sendBroadcast(Intent(PowerManager.ACTION_POWER_SAVE_MODE_CHANGED))
        shadowOf(Looper.getMainLooper()).idle()
    }

    @Test(timeout = TEST_TIMEOUT_MILLIS)
    fun `the flow starts with the current battery saver state`() = runBlocking {
        shadow.setIsPowerSaveMode(true)
        val seen = Channel<Boolean>(Channel.UNLIMITED)
        val collecting = launch(Dispatchers.Unconfined) { powerSaveModeFlow(application).collect { seen.send(it) } }

        assertEquals(true, withTimeout(WAIT_MILLIS) { seen.receive() })
        collecting.cancel()
    }

    @Test(timeout = TEST_TIMEOUT_MILLIS)
    fun `the flow reports each change the platform broadcasts`() = runBlocking {
        shadow.setIsPowerSaveMode(false)
        val seen = Channel<Boolean>(Channel.UNLIMITED)
        val collecting = launch(Dispatchers.Unconfined) { powerSaveModeFlow(application).collect { seen.send(it) } }
        assertEquals(false, withTimeout(WAIT_MILLIS) { seen.receive() })

        broadcastChange(powerSave = true)
        assertEquals(true, withTimeout(WAIT_MILLIS) { seen.receive() })
        broadcastChange(powerSave = false)
        assertEquals(false, withTimeout(WAIT_MILLIS) { seen.receive() })
        collecting.cancel()
    }
}

private const val TEST_TIMEOUT_MILLIS = 30_000L
private const val WAIT_MILLIS = 5_000L
