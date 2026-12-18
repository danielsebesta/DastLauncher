package dev.sebesta.dastlauncher.feature.home.dastbutton

import android.content.Intent
import dev.sebesta.dastlauncher.data.settings.DastButtonAction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SystemAppIntentsTest {
    @Test
    fun voiceAssistantLaunchesTheDefaultAssistantBeforeTheVoiceCommandFallback() {
        assertEquals(
            listOf(Intent.ACTION_ASSIST, Intent.ACTION_VOICE_COMMAND),
            SystemAppIntents.forLaunch(DastButtonAction.VoiceAssistant).map { it.action },
        )
        assertEquals(
            listOf(Intent.ACTION_ASSIST, Intent.ACTION_VOICE_COMMAND),
            SystemAppIntents.forQuery(DastButtonAction.VoiceAssistant).map { it.action },
        )
    }

    @Test
    fun everySystemAppActionHasALaunchIntent() {
        SystemAppIntents.actions.forEach { action ->
            assertTrue("$action has no launch intent", SystemAppIntents.forLaunch(action).isNotEmpty())
        }
    }
}
