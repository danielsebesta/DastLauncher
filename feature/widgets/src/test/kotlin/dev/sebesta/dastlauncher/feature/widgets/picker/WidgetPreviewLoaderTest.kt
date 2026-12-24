package dev.sebesta.dastlauncher.feature.widgets.picker

import android.appwidget.AppWidgetProviderInfo
import android.content.ComponentName
import android.content.Context
import android.os.Build
import android.os.Process
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.feature.widgets.bind.ProviderSelection
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
class WidgetPreviewLoaderTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val info = AppWidgetProviderInfo().apply {
        provider = ComponentName(context.packageName, "Widget")
        initialLayout = REAL_LAYOUT
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) previewLayout = PREVIEW_LAYOUT
    }

    private fun load() = WidgetPreviewLoader(context).load(
        ProviderSelection(info = info, profile = Process.myUserHandle(), label = "Widget", heightDp = 120),
    )

    @Test
    @Config(sdk = [34])
    fun `a provider's preview layout is drawn without touching the real layout`() {
        val preview = load() as WidgetPreview.Live

        assertEquals(PREVIEW_LAYOUT, preview.info.initialLayout)
        assertEquals(REAL_LAYOUT, info.initialLayout)
    }

    @Test
    @Config(sdk = [30])
    fun `before Android 12 there is no preview layout`() {
        assertEquals(WidgetPreview.None, load())
    }

    private companion object {
        const val REAL_LAYOUT = 1
        const val PREVIEW_LAYOUT = 2
    }
}
