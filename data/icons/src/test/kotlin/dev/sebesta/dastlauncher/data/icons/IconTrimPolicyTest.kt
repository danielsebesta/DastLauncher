package dev.sebesta.dastlauncher.data.icons

import android.content.ComponentCallbacks2
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class IconTrimPolicyTest {
    @Test
    @Suppress("DEPRECATION")
    fun `the first screen's icons are dropped only under critical memory pressure`() {
        assertFalse(IconTrimPolicy.dropsFirstScreenIcons(ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN))
        assertFalse(IconTrimPolicy.dropsFirstScreenIcons(ComponentCallbacks2.TRIM_MEMORY_BACKGROUND))
        assertFalse(IconTrimPolicy.dropsFirstScreenIcons(ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW))
        assertTrue(IconTrimPolicy.dropsFirstScreenIcons(ComponentCallbacks2.TRIM_MEMORY_RUNNING_CRITICAL))
        assertTrue(IconTrimPolicy.dropsFirstScreenIcons(ComponentCallbacks2.TRIM_MEMORY_COMPLETE))
    }
}
