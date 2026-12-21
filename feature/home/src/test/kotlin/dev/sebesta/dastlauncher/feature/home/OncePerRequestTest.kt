package dev.sebesta.dastlauncher.feature.home

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createComposeRule
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class OncePerRequestTest {
    @get:Rule
    val compose = createComposeRule()

    private var requests by mutableIntStateOf(0)
    private var ran = 0

    @Test
    fun `a served request does not run again when the screen is recreated`() {
        val restoration = StateRestorationTester(compose)
        restoration.setContent { OncePerRequest(requests) { ran++ } }
        requests = 1
        compose.waitForIdle()
        assertEquals(1, ran)

        restoration.emulateSavedInstanceStateRestore()
        compose.waitForIdle()
        assertEquals(1, ran)

        requests = 2
        compose.waitForIdle()
        assertEquals(2, ran)
    }

    @Test
    fun `counting from zero again after process death still serves the next request`() {
        val restoration = StateRestorationTester(compose)
        requests = 1
        restoration.setContent { OncePerRequest(requests) { ran++ } }
        compose.waitForIdle()

        requests = 0
        restoration.emulateSavedInstanceStateRestore()
        compose.waitForIdle()
        requests = 1
        compose.waitForIdle()

        assertEquals(2, ran)
    }
}
