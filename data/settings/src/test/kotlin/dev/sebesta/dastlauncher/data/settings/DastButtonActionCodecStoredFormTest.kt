package dev.sebesta.dastlauncher.data.settings

import dev.sebesta.dastlauncher.core.gestures.BoundAppProfile
import dev.sebesta.dastlauncher.core.gestures.GestureAction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

/** The stored form of a Dast Button action, its fixed catalogue and the legacy carry-over. */
class DastButtonActionCodecStoredFormTest {
    private val fallback = DastButtonAction.Search
    private val app = GestureAction.OpenApp("example.app", "example.Main", BoundAppProfile.Work)

    @Test
    fun `every fixed action round-trips through its wire name`() {
        val fixed = listOf(
            DastButtonAction.Search to "search",
            DastButtonAction.Flashlight to "flashlight",
            DastButtonAction.Camera to "camera",
            DastButtonAction.NotificationSummary to "notification_summary",
            DastButtonAction.QuickActions to "quick_actions",
            DastButtonAction.LockScreen to "lock_screen",
            DastButtonAction.NotificationShade to "notification_shade",
            DastButtonAction.AddWidget to "add_widget",
            DastButtonAction.OpenSettings to "open_settings",
            DastButtonAction.Calculator to "calculator",
            DastButtonAction.Alarms to "alarms",
            DastButtonAction.Calendar to "calendar",
            DastButtonAction.VoiceAssistant to "voice_assistant",
            DastButtonAction.Nothing to "nothing",
        )

        for ((action, wire) in fixed) {
            assertEquals(wire, DastButtonActionCodec.encode(action))
            assertEquals(action, DastButtonActionCodec.decode(wire, fallback))
            assertEquals(wire, DastButtonActionCodec.nameOf(action))
            assertEquals(action, DastButtonActionCodec.fixed(wire))
        }
    }

    @Test
    fun `the fixed catalogue is the picker order without open-app or nothing`() {
        assertEquals(
            listOf(
                DastButtonAction.Search,
                DastButtonAction.Flashlight,
                DastButtonAction.Camera,
                DastButtonAction.NotificationSummary,
                DastButtonAction.QuickActions,
                DastButtonAction.LockScreen,
                DastButtonAction.NotificationShade,
                DastButtonAction.AddWidget,
                DastButtonAction.OpenSettings,
                DastButtonAction.Calculator,
                DastButtonAction.Alarms,
                DastButtonAction.Calendar,
                DastButtonAction.VoiceAssistant,
            ),
            DastButtonAction.Fixed,
        )
    }

    @Test
    fun `an open-app action stores the gesture payload`() {
        val action = DastButtonAction.OpenApp(app)

        assertEquals("open_app|example.app|example.Main|Work", DastButtonActionCodec.encode(action))
        assertEquals(action, DastButtonActionCodec.decode("open_app|example.app|example.Main|Work", fallback))
        assertNull(DastButtonActionCodec.nameOf(action))
    }

    @Test
    fun `a shortcut stores its id last and keeps separators inside the id`() {
        val action = DastButtonAction.Shortcut(app, "new|tab")

        assertEquals("shortcut|example.app|example.Main|Work|new|tab", DastButtonActionCodec.encode(action))
        assertEquals(action, DastButtonActionCodec.decode("shortcut|example.app|example.Main|Work|new|tab", fallback))
        assertNull(DastButtonActionCodec.nameOf(action))
    }

    @Test
    fun `a shortcut toString never prints the shortcut id`() {
        val printed = DastButtonAction.Shortcut(app, "private-shortcut-id").toString()

        assertFalse(printed.contains("private-shortcut-id"))
        assertEquals("Shortcut(package=example.app, profile=Work)", printed)
    }

    @Test
    fun `a private space app cannot be stored as a button action`() {
        assertEquals(
            fallback,
            DastButtonActionCodec.decode("open_app|example.secret|example.Main|Private", fallback),
        )
        assertEquals(
            fallback,
            DastButtonActionCodec.decode("shortcut|example.secret|example.Main|Private|open", fallback),
        )
    }

    @Test
    fun `absent blank unknown and damaged values read as the default`() {
        assertEquals(fallback, DastButtonActionCodec.decode(null, fallback))
        assertEquals(fallback, DastButtonActionCodec.decode("  ", fallback))
        assertEquals(fallback, DastButtonActionCodec.decode("open_portal", fallback))
        assertEquals(fallback, DastButtonActionCodec.decode("open_app|example.app", fallback))
        assertEquals(fallback, DastButtonActionCodec.decode("shortcut|example.app|example.Main|Work", fallback))
        assertEquals(fallback, DastButtonActionCodec.decode("shortcut|example.app|example.Main|Work| ", fallback))
        assertEquals(fallback, DastButtonActionCodec.decode("shortcut||example.Main|Work|open", fallback))
    }

    @Test
    fun `surrounding space is trimmed but names stay case-sensitive`() {
        assertEquals(DastButtonAction.Camera, DastButtonActionCodec.decode(" camera ", fallback))
        assertEquals(fallback, DastButtonActionCodec.decode("Camera", fallback))
    }

    @Test
    fun `fixed lookup is null for absent and unknown names`() {
        assertNull(DastButtonActionCodec.fixed(null))
        assertNull(DastButtonActionCodec.fixed(""))
        assertNull(DastButtonActionCodec.fixed("open_app|example.app|example.Main|Work"))
    }

    @Test
    fun `the legacy action-button values carry over search and camera only`() {
        assertEquals(DastButtonAction.Search, legacyActionButtonAction("Search"))
        assertEquals(DastButtonAction.Camera, legacyActionButtonAction("Camera"))
        assertNull(legacyActionButtonAction("search"))
        assertNull(legacyActionButtonAction("Flashlight"))
        assertNull(legacyActionButtonAction(null))
    }

    @Test
    fun `slots read and replace only their own action`() {
        val settings = DastButtonSettings(tap = DastButtonAction.Search, swipeUp = DastButtonAction.Camera)

        assertEquals(DastButtonAction.Search, settings[DastButtonSlot.Tap])
        assertEquals(DastButtonAction.Camera, settings[DastButtonSlot.SwipeUp])
        assertEquals(
            DastButtonSettings(tap = DastButtonAction.Flashlight, swipeUp = DastButtonAction.Camera),
            settings.with(DastButtonSlot.Tap, DastButtonAction.Flashlight),
        )
        assertEquals(
            DastButtonSettings(tap = DastButtonAction.Search, swipeUp = DastButtonAction.Nothing),
            settings.with(DastButtonSlot.SwipeUp, DastButtonAction.Nothing),
        )
    }
}
