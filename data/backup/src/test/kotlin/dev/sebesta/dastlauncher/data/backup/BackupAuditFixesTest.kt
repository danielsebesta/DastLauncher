package dev.sebesta.dastlauncher.data.backup

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/**
 * Regression tests carried over from the first backup-audit fix set, adapted to the unified
 * semantics: a missing section reads as empty and is named and warned about (spec rule 50),
 * instead of invalidating the section.
 */
class BackupAuditFixesTest {
    @Test
    fun aMissingSectionIsNamedAndWarnedAboutInsteadOfInvalid() {
        val ready = parseText(MINIMAL_BACKUP) as BackupReady

        assertTrue(BackupSection.FAVOURITES_AND_FOLDERS in ready.missingSections)
        assertTrue(BackupSection.SETTINGS in ready.missingSections)
        assertFalse(BackupSection.FAVOURITES_AND_FOLDERS in ready.invalidSections)
        assertFalse(BackupSection.SETTINGS in ready.invalidSections)
    }

    @Test
    fun aMistypedKnownSettingInvalidatesTheSection() {
        val json = MINIMAL_BACKUP.dropLast(1) +
            ""","settings":{"theme":true},"webSearch":{}}"""
        val ready = parseText(json) as BackupReady

        assertTrue(BackupSection.SETTINGS in ready.invalidSections)
    }

    @Test
    fun duplicateItemsAreKeptOnceAndBidiLabelsAreRefused() {
        val favourite =
            """{"packageName":"com.example.mail","activityName":".Main","profileKind":"personal","order":0}"""
        val json = MINIMAL_BACKUP.dropLast(1) +
            ""","settings":{},"webSearch":{},"folders":[],"favourites":[$favourite,$favourite]}"""
        val ready = parseText(json) as BackupReady
        assertEquals(1, ready.document.layout.favourites.size)

        val rename = """{"packageName":"com.example.mail","activityName":".Main","profileKind":"personal",""" +
            """"label":"Mail\u202Egnp"}"""
        val spoofed = parseText(
            MINIMAL_BACKUP.dropLast(1) + ""","renames":[$rename]}""",
        ) as BackupReady
        assertTrue(BackupSection.RENAMES in spoofed.invalidSections)
    }

    @Test
    fun decryptRefusesAnEmptyPasswordAndOversizedInput() {
        val encrypted = EncryptedBackupCodec.encrypt("plain".encodeToByteArray(), "heslo".toCharArray())

        assertTrue(EncryptedBackupCodec.decrypt(encrypted, charArrayOf()) is EncryptedBackupRefused)
        val oversized = encrypted + ByteArray(BackupCodec.MAX_DOCUMENT_BYTES)
        assertTrue(EncryptedBackupCodec.decrypt(oversized, "heslo".toCharArray()) is EncryptedBackupRefused)
    }

    @Test
    fun serialisingANewerDocumentIsRefusedInsteadOfDowngradingIt() {
        val ready = parseText(MINIMAL_BACKUP) as BackupReady

        assertThrows(IllegalArgumentException::class.java) {
            BackupCodec.serialise(ready.document.copy(formatVersion = 99))
        }
    }

    @Test
    fun foldersSharingANameAreNotMergedOnExportOrImport() {
        val exported = BackupCodec.export(
            ExportRequest(
                appVersion = "1.0.0",
                writtenOn = LocalDate.of(2026, 12, 12),
                includeUsageHistory = false,
                settings = BackupSettings(),
                webSearch = document().webSearch,
                stored = StoredLauncherData(
                    entries = listOf(
                        storedEntry("com.example.mail", StoredFolderMembership("Everyday", 0)),
                        storedEntry("com.example.calendar", StoredFolderMembership("Everyday", 1)),
                    ),
                ),
            ),
        )
        assertEquals(2, exported.layout.folders.size)
        assertEquals(listOf(0, 1), exported.layout.folders.map { it.order })

        val summary = requirePlan(
            plan(
                document = exported,
                apps = installed(ref("com.example.mail"), ref("com.example.calendar")),
            ),
        )
        assertEquals(2, summary.applied.folders?.size)
    }

    @Test
    fun anIconChoiceWithAMissingPackIsNotAlsoCountedAsAMissingApp() {
        val summary = requirePlan(
            plan(
                document = document(
                    iconChoices = listOf(
                        IconChoice(ref("com.example.gone"), "com.example.icons", "mail"),
                    ),
                ),
                apps = installed(ref("com.example.mail")),
            ),
        )

        assertEquals(1, summary.counts.missingIconPacks)
        assertEquals(0, summary.counts.missingApps)
        assertEquals(1, summary.skipped.size)
    }

    private fun storedEntry(packageName: String, folder: StoredFolderMembership): StoredEntry = StoredEntry(
        identity = StoredIdentity(packageName, ".Main", StoredProfile.PERSONAL, profileSerial = 1),
        favouriteOrder = null,
        folder = folder,
        customLabel = null,
        hiddenLevel = null,
        icon = null,
    )
}
