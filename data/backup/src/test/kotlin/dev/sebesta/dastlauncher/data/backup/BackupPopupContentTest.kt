package dev.sebesta.dastlauncher.data.backup

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupPopupContentTest {
    @Test
    fun serialiseParseRoundTrip() {
        val choice = PopupContentOverride(
            app = ref("com.example.mail", ".Inbox"),
            hidden = setOf(PopupContentBlock.WIDGET, PopupContentBlock.SHORTCUTS),
        )
        val exported = document(popupContent = listOf(choice))

        val parsed = BackupCodec.parse(BackupCodec.serialise(exported).encodeToByteArray())

        assertTrue(parsed is BackupReady)
        val ready = parsed as BackupReady
        assertEquals(emptySet<BackupSection>(), ready.invalidSections)
        assertEquals(listOf(choice), ready.document.layout.popupContent)
    }

    @Test
    fun aFileWithoutPopupContentReadsAsTheDefault() {
        val parsed = parseText(MINIMAL_BACKUP)

        assertTrue(parsed is BackupReady)
        val ready = parsed as BackupReady
        assertEquals(emptyList<PopupContentOverride>(), ready.document.layout.popupContent)
        assertTrue(BackupSection.POPUP_CONTENT !in ready.invalidSections)
    }

    @Test
    fun aPrivateSpacePopupContentRowIsDropped() {
        val json = """
            {"formatName":"dastlauncher-backup","formatVersion":1,"appVersion":"1","writtenOn":"2026-12-12",
             "popupContent":[
               {"packageName":"com.example.vault","activityName":".Secret","profileKind":"private",
                "hidden":["widget"]},
               {"packageName":"com.example.mail","activityName":".Inbox","profileKind":"personal",
                "hidden":["notifications"]}
             ]}
        """.trimIndent()

        val parsed = parseText(json)

        assertTrue(parsed is BackupReady)
        val ready = parsed as BackupReady
        assertEquals(
            listOf(
                PopupContentOverride(
                    app = ref("com.example.mail", ".Inbox"),
                    hidden = setOf(PopupContentBlock.NOTIFICATIONS),
                ),
            ),
            ready.document.layout.popupContent,
        )
    }

    @Test
    fun anUnknownPopupBlockDropsOnlyItsRow() {
        val json = """
            {"formatName":"dastlauncher-backup","formatVersion":1,"appVersion":"1","writtenOn":"2026-12-12",
             "popupContent":[
               {"packageName":"com.example.mail","activityName":".Inbox","profileKind":"personal",
                "hidden":["hologram"]},
               {"packageName":"com.example.maps","activityName":".Main","profileKind":"personal",
                "hidden":["widget"]}
             ]}
        """.trimIndent()

        val parsed = parseText(json)

        assertTrue(parsed is BackupReady)
        val ready = parsed as BackupReady
        assertEquals(emptySet<BackupSection>(), ready.invalidSections)
        assertEquals(
            listOf(
                PopupContentOverride(
                    app = ref("com.example.maps"),
                    hidden = setOf(PopupContentBlock.WIDGET),
                ),
            ),
            ready.document.layout.popupContent,
        )
    }
}
