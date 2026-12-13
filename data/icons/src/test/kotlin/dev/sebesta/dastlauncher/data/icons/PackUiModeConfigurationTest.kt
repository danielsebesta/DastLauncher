package dev.sebesta.dastlauncher.data.icons

import android.content.res.Configuration
import android.graphics.Color
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.designsystem.theme.ThemeMode
import dev.sebesta.dastlauncher.data.icons.test.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PackUiModeConfigurationTest {
    @Test
    fun `effective configuration threads forced light and dark ui mode`() {
        val host = Configuration().apply { uiMode = Configuration.UI_MODE_NIGHT_YES }
        val light = IconThemeConfiguration.effective(host, ThemeMode.Light)
        val dark = IconThemeConfiguration.effective(host, ThemeMode.PureBlack)
        assertEquals(Configuration.UI_MODE_NIGHT_NO, light.uiMode and Configuration.UI_MODE_NIGHT_MASK)
        assertEquals(Configuration.UI_MODE_NIGHT_YES, dark.uiMode and Configuration.UI_MODE_NIGHT_MASK)
    }

    @Test
    fun `host resources follow night qualifiers for pack loading`() {
        val context = ApplicationProvider.getApplicationContext<android.app.Application>()
        val day = Configuration(context.resources.configuration)
        day.uiMode = day.uiMode and Configuration.UI_MODE_NIGHT_MASK.inv() or Configuration.UI_MODE_NIGHT_NO
        val night = Configuration(day).apply {
            uiMode = uiMode and Configuration.UI_MODE_NIGHT_MASK.inv() or Configuration.UI_MODE_NIGHT_YES
        }
        val dayColor = context.createConfigurationContext(day).resources.getColor(R.color.pack_uimode_probe, null)
        val nightColor = context.createConfigurationContext(night).resources.getColor(R.color.pack_uimode_probe, null)
        assertNotEquals(dayColor, nightColor)
        assertEquals(Color.RED, dayColor)
        assertEquals(Color.BLUE, nightColor)
    }
}
