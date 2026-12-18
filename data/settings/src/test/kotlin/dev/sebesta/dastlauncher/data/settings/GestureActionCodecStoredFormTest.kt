package dev.sebesta.dastlauncher.data.settings

import dev.sebesta.dastlauncher.core.gestures.BoundAppProfile
import dev.sebesta.dastlauncher.core.gestures.GestureAction
import org.junit.Assert.assertEquals
import org.junit.Test

/** The stored form of a gesture binding: stable wire names, legacy names, damaged values. */
class GestureActionCodecStoredFormTest {
    private val fallback = GestureAction.OpenSearch

    @Test
    fun `every fixed action round-trips through its wire name`() {
        val fixed = listOf(
            GestureAction.Nothing to "nothing",
            GestureAction.OpenSearch to "open_search",
            GestureAction.OpenAppList to "open_app_list",
            GestureAction.OpenWidgetPage to "open_widget_page",
            GestureAction.OpenHomeMenu to "home_menu",
            GestureAction.NotificationShade to "notification_shade",
            GestureAction.QuickSettings to "quick_settings",
            GestureAction.LockScreen to "lock_screen",
            GestureAction.OpenSettings to "open_settings",
            GestureAction.OpenAppSheet to "open_app_sheet",
            GestureAction.OpenAppInfo to "open_app_info",
        )

        for ((action, wire) in fixed) {
            assertEquals(wire, GestureActionCodec.encode(action))
            assertEquals(action, GestureActionCodec.decode(wire, fallback))
        }
    }

    @Test
    fun `an open-app binding stores package activity and profile`() {
        val action = GestureAction.OpenApp("example.app", "example.Main", BoundAppProfile.Work)

        assertEquals("open_app|example.app|example.Main|Work", GestureActionCodec.encode(action))
        assertEquals(action, GestureActionCodec.decode("open_app|example.app|example.Main|Work", fallback))
        assertEquals(
            GestureAction.OpenApp("example.app", "example.Main", BoundAppProfile.Personal),
            GestureActionCodec.decode("open_app|example.app|example.Main|Personal", fallback),
        )
    }

    @Test
    fun `a private space profile is never a stored binding`() {
        // BoundAppProfile has no Private entry, so a planted or newer value naming one
        // fails closed to the gesture's default instead of binding a private app.
        assertEquals(
            fallback,
            GestureActionCodec.decode("open_app|example.secret|example.Main|Private", fallback),
        )
        assertEquals(
            fallback,
            GestureActionCodec.decode("open_app|example.secret|example.Main|private", fallback),
        )
    }

    @Test
    fun `legacy payload-less enum names still read`() {
        assertEquals(GestureAction.OpenSearch, GestureActionCodec.decode("OpenSearch", fallback))
        assertEquals(GestureAction.OpenAppList, GestureActionCodec.decode("OpenAppList", fallback))
        assertEquals(GestureAction.OpenHomeMenu, GestureActionCodec.decode("OpenHomeMenu", fallback))
        assertEquals(GestureAction.NotificationShade, GestureActionCodec.decode("NotificationShade", fallback))
        assertEquals(GestureAction.LockScreen, GestureActionCodec.decode("LockScreen", fallback))
    }

    @Test
    fun `the legacy open-an-app entry reads as unbound not as the default`() {
        // It named no app, so there is nothing to bind; the caller's default must not win.
        assertEquals(GestureAction.Nothing, GestureActionCodec.decode("OpenAnApp", fallback))
        assertEquals(GestureAction.Nothing, GestureActionCodec.decode("open_an_app", fallback))
    }

    @Test
    fun `names read case-insensitively and surrounding space is trimmed`() {
        assertEquals(GestureAction.OpenSearch, GestureActionCodec.decode("  OPEN_SEARCH ", fallback))
        assertEquals(GestureAction.Nothing, GestureActionCodec.decode("Nothing", fallback))
    }

    @Test
    fun `absent blank and unknown values read as the default`() {
        assertEquals(fallback, GestureActionCodec.decode(null, fallback))
        assertEquals(fallback, GestureActionCodec.decode("", fallback))
        assertEquals(fallback, GestureActionCodec.decode("   ", fallback))
        assertEquals(fallback, GestureActionCodec.decode("open_portal", fallback))
    }

    @Test
    fun `a damaged open-app payload reads as the default`() {
        assertEquals(fallback, GestureActionCodec.decode("open_app|example.app", fallback))
        assertEquals(fallback, GestureActionCodec.decode("open_app|example.app|example.Main", fallback))
        assertEquals(
            fallback,
            GestureActionCodec.decode("open_app|example.app|example.Main|Personal|extra", fallback),
        )
        assertEquals(fallback, GestureActionCodec.decode("open_app||example.Main|Personal", fallback))
        assertEquals(fallback, GestureActionCodec.decode("open_app|example.app| |Personal", fallback))
        assertEquals(fallback, GestureActionCodec.decode("open_app|example.app|example.Main|Clone", fallback))
    }

    @Test
    fun `the stored-value extensions agree with the codec`() {
        val action = GestureAction.OpenApp("example.app", "example.Main", BoundAppProfile.Personal)

        assertEquals(GestureActionCodec.encode(action), action.toStoredValue())
        assertEquals(action, action.toStoredValue().toBoundGesture(fallback))
        assertEquals(fallback, null.toBoundGesture(fallback))
    }
}
