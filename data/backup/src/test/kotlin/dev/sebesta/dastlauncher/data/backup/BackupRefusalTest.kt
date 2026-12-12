package dev.sebesta.dastlauncher.data.backup

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Arrays

class BackupRefusalTest {
    @Test
    fun refusesAnUnreadableFile() {
        assertEquals(ReadRefusal.UNREADABLE, refusal(""))
        assertEquals(ReadRefusal.UNREADABLE, refusal("{"))
        assertEquals(ReadRefusal.UNREADABLE, refusal("[]"))
        assertEquals(
            ReadRefusal.UNREADABLE,
            BackupCodec.parse(byteArrayOf(INVALID_UTF8)).let {
                (it as BackupRefused).reason
            },
        )
        assertEquals(
            ReadRefusal.UNREADABLE,
            refusal(MINIMAL_BACKUP.replace(""""formatVersion":1""", """"formatVersion":"1"""")),
        )
        assertEquals(ReadRefusal.UNREADABLE, refusal(duplicateFormatName()))
    }

    @Test
    fun refusesADifferentFormat() {
        val json = MINIMAL_BACKUP.replace("dastlauncher-backup", "other-backup")
        assertEquals(ReadRefusal.WRONG_FORMAT, refusal(json))
        assertEquals("The file is not a DastLauncher backup.", ReadRefusal.WRONG_FORMAT.message)
    }

    @Test
    fun refusesAFileOverFiveMegabytesAndAcceptsTheBoundary() {
        val exact = padded(0)
        val over = padded(1)

        assertEquals(BackupCodec.MAX_DOCUMENT_BYTES, exact.size)
        assertTrue(BackupCodec.parse(exact) is BackupReady)
        assertEquals(ReadRefusal.TOO_LARGE, (BackupCodec.parse(over) as BackupRefused).reason)
        assertEquals("The file is larger than 5 MB.", ReadRefusal.TOO_LARGE.message)
    }

    @Test
    fun acceptsALeadingUtf8Bom() {
        val bytes = byteArrayOf(BOM_FIRST, BOM_SECOND, BOM_THIRD) + MINIMAL_BACKUP.encodeToByteArray()
        assertTrue(BackupCodec.parse(bytes) is BackupReady)
    }

    @Test
    fun unknownFieldAndUnknownValueStillImport() {
        val json = """
            {
              "formatName": "dastlauncher-backup",
              "formatVersion": 1,
              "appVersion": "1.0.0",
              "writtenOn": "2026-12-12",
              "futureSection": {"ignored": true},
              "settings": {"theme": "sepia", "thumb_side": "left", "show_private_space": true},
              "favourites": [
                {
                  "packageName": "com.example.mail",
                  "activityName": ".Inbox",
                  "profileKind": "personal",
                  "order": 0,
                  "note": "ignored"
                }
              ]
            }
        """.trimIndent()
        val ready = parseText(json) as BackupReady
        val outcome = plan(
            document = ready.document,
            apps = installed(ref("com.example.mail", ".Inbox"), ref("com.example.other")),
            invalid = ready.invalidSections,
        )
        val summary = requirePlan(outcome)

        assertEquals(SettingKey.THEME_SYSTEM, summary.applied.settings?.choices?.getValue(SettingKey.THEME))
        assertEquals(SettingKey.THUMB_LEFT, summary.applied.settings?.choices?.getValue(SettingKey.THUMB_SIDE))
        assertFalse(summary.applied.settings?.flags?.containsKey("show_private_space") == true)
        assertEquals("com.example.mail", summary.applied.favourites?.single()?.app?.packageName)
        assertFalse(summary.warnings.contains(BackupCodec.NEWER_VERSION_WARNING))
    }

    @Test
    fun newerVersionIsReadAndWarns() {
        val json = MINIMAL_BACKUP.replace("\"formatVersion\":1", "\"formatVersion\":2")
            .dropLast(1) +
            ""","favourites":[${appRecord("com.example.mail", ".Inbox", "personal", 0)}]}"""
        val ready = parseText(json) as BackupReady
        val summary = requirePlan(
            plan(
                document = ready.document,
                apps = installed(ref("com.example.mail", ".Inbox"), ref("com.example.other")),
                invalid = ready.invalidSections,
            ),
        )

        assertEquals(2, ready.document.formatVersion)
        assertTrue(summary.warnings.contains(BackupCodec.NEWER_VERSION_WARNING))
        assertEquals("com.example.mail", summary.applied.favourites?.single()?.app?.packageName)
    }

    @Test
    fun anInvalidSectionDoesNotBlockTheOthers() {
        val json = MINIMAL_BACKUP.dropLast(1) +
            ""","renames":{},"favourites":[${appRecord("com.example.mail", ".Inbox", "personal", 0)}]}"""
        val ready = parseText(json) as BackupReady
        val summary = requirePlan(
            plan(
                document = ready.document,
                apps = installed(ref("com.example.mail", ".Inbox"), ref("com.example.other")),
                invalid = ready.invalidSections,
            ),
        )

        assertTrue(ready.invalidSections.contains(BackupSection.RENAMES))
        assertNull(summary.applied.renames)
        assertEquals("com.example.mail", summary.applied.favourites?.single()?.app?.packageName)
    }

    @Test
    fun privateProfileItemsAreNotImported() {
        val privateApp = appRecord("com.example.privatevault", ".Secret", "private", 0)
        val mail = appRecord("com.example.mail", ".Inbox", "personal", 1)
        val json = MINIMAL_BACKUP.dropLast(1) + ""","favourites":[$privateApp,$mail]}"""
        val ready = parseText(json) as BackupReady

        assertEquals(listOf("com.example.mail"), ready.document.layout.favourites.map { it.app.packageName })
        assertFalse(BackupCodec.serialise(ready.document).contains("com.example.privatevault"))
    }
}

private fun refusal(json: String): ReadRefusal = (parseText(json) as BackupRefused).reason

private fun duplicateFormatName(): String {
    val name = """"formatName":"dastlauncher-backup""""
    val rest = """"formatVersion":1,"appVersion":"1","writtenOn":"2026-12-12""""
    return "{$name,$name,$rest}"
}

private fun appRecord(packageName: String, activity: String, profile: String, order: Int): String =
    """{"packageName":"$packageName","activityName":"$activity","profileKind":"$profile","order":$order}"""

private fun padded(extra: Int): ByteArray {
    val core = MINIMAL_BACKUP.encodeToByteArray()
    val bytes = ByteArray(BackupCodec.MAX_DOCUMENT_BYTES + extra)
    core.copyInto(bytes)
    Arrays.fill(bytes, core.size, bytes.size, SPACE)
    return bytes
}

private const val INVALID_UTF8: Byte = -1
private const val SPACE: Byte = 32
private const val BOM_FIRST: Byte = -17
private const val BOM_SECOND: Byte = -69
private const val BOM_THIRD: Byte = -65
