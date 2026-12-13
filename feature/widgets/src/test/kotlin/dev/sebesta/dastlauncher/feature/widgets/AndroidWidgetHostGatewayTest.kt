package dev.sebesta.dastlauncher.feature.widgets

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.feature.widgets.host.AndroidWidgetHostGateway
import dev.sebesta.dastlauncher.feature.widgets.host.DastAppWidgetHostView
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class AndroidWidgetHostGatewayTest {
    private val gateway = AndroidWidgetHostGateway(ApplicationProvider.getApplicationContext<Context>())

    @Test
    fun `the host creates its own host view`() {
        val view = gateway.createView(appWidgetId = 3, info = providerInfo())

        assertTrue(view is DastAppWidgetHostView)
        assertEquals(3, view.appWidgetId)
    }

    @Test
    fun `listening starts and stops without a view`() {
        gateway.startListening()
        gateway.stopListening()
    }
}
