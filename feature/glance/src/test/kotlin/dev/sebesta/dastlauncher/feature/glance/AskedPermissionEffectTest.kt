package dev.sebesta.dastlauncher.feature.glance

import android.Manifest
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.result.ActivityResultRegistry
import androidx.activity.result.ActivityResultRegistryOwner
import androidx.activity.result.contract.ActivityResultContract
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.core.app.ActivityOptionsCompat
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class AskedPermissionEffectTest {
    @get:Rule
    val compose = createComposeRule()

    private val asked = mutableListOf<Any?>()
    private var toAsk by mutableStateOf(false)

    private val owner = object : ActivityResultRegistryOwner {
        override val activityResultRegistry = object : ActivityResultRegistry() {
            override fun <I, O> onLaunch(
                requestCode: Int,
                contract: ActivityResultContract<I, O>,
                input: I,
                options: ActivityOptionsCompat?,
            ) {
                asked += input
            }
        }
    }

    @Test
    fun aRotationWhileTheQuestionIsOpenDoesNotAskAgain() {
        val screen = StateRestorationTester(compose)
        screen.setContent {
            CompositionLocalProvider(LocalActivityResultRegistryOwner provides owner) {
                AskedPermissionEffect(Manifest.permission.READ_CALENDAR, toAsk) { _, _, _ -> }
            }
        }
        toAsk = true
        compose.waitForIdle()
        screen.emulateSavedInstanceStateRestore()
        compose.waitForIdle()
        assertEquals(listOf(Manifest.permission.READ_CALENDAR), asked)

        toAsk = false
        compose.waitForIdle()
        toAsk = true
        compose.waitForIdle()
        assertEquals("a later question is asked", 2, asked.size)
    }
}
