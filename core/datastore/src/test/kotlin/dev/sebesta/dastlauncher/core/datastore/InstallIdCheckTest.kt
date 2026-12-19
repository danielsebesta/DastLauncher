package dev.sebesta.dastlauncher.core.datastore

import dev.sebesta.dastlauncher.core.datastore.internal.InstallIdCheck
import dev.sebesta.dastlauncher.core.datastore.internal.InstallIdFile
import dev.sebesta.dastlauncher.core.datastore.internal.InstallResetRegistry
import dev.sebesta.dastlauncher.core.datastore.internal.StoredData
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.util.UUID

class InstallIdCheckTest {
    @get:Rule
    val temporaryFolder = TemporaryFolder()

    private lateinit var filesDir: File
    private lateinit var cacheDir: File
    private lateinit var databaseDir: File
    private lateinit var sharedPrefsDir: File
    private lateinit var noBackupDir: File
    private lateinit var settingsStore: FakeSettingsStore
    private lateinit var settingsReset: FakeStore
    private lateinit var databaseReset: FakeStore
    private lateinit var prefsReset: FakeStore

    private val settingsFile: File
        get() = File(filesDir, "datastore/settings.preferences_pb")

    private val installIdFile: File
        get() = File(noBackupDir, InstallIdFile.FILE_NAME)

    private val databaseFile: File
        get() = File(databaseDir, "dastlauncher.db")

    private val pickedIcon: File
        get() = File(filesDir, "icons/picked/com.example.png")

    private val onboardingPrefs: File
        get() = File(sharedPrefsDir, "onboarding.xml")

    private val preImportCopy: File
        get() = File(noBackupDir, "pre-import-backup")

    private val cachedImage: File
        get() = File(cacheDir, "image-loader/1.image")

    @Before
    fun setUp() {
        val dataDir = temporaryFolder.newFolder("data")
        filesDir = File(dataDir, "files")
        cacheDir = File(dataDir, "cache")
        databaseDir = File(dataDir, "databases")
        sharedPrefsDir = File(dataDir, "shared_prefs")
        noBackupDir = File(dataDir, "noBackup")
        settingsStore = FakeSettingsStore(settingsFile)
        settingsReset = FakeStore("settings") { settingsStore.write(emptyMap()) }
        databaseReset = FakeStore("database", file = databaseFile)
        prefsReset = FakeStore("onboarding", file = onboardingPrefs)
    }

    @Test
    fun firstStartWritesBothCopies() {
        assertEquals(InstallState.FreshInstall, check())

        val installId = storedInstallId()
        UUID.fromString(installId)
        assertEquals(installId, settingsStore.read()[FakeSettingsStore.INSTALL_ID])
        assertEquals(setOf(FakeSettingsStore.INSTALL_ID), settingsStore.read().keys)
        assertResets(1)
        assertEquals(listOf("datastore"), filesDir.list()?.toList())
        assertFalse(databaseDir.exists())
    }

    @Test
    fun restartWithEqualCopiesKeepsEverything() {
        val installId = oldInstallId()
        storeData(installId = installId, settingsId = installId)

        assertEquals(InstallState.Unchanged, check())

        assertEquals(installId, storedInstallId())
        assertEquals(
            mapOf(FakeSettingsStore.THEME to "dark", FakeSettingsStore.INSTALL_ID to installId),
            settingsStore.read(),
        )
        assertResets(0)
        assertTrue(onboardingPrefs.isFile)
        assertTrue(databaseFile.isFile)
        assertTrue(pickedIcon.isFile)
        assertTrue(preImportCopy.isFile)
        assertTrue(cachedImage.isFile)
    }

    @Test
    fun differentCopiesDiscardStoredData() {
        val referenceCopy = oldInstallId()
        val settingsCopy = oldInstallId()
        storeData(installId = referenceCopy, settingsId = settingsCopy)

        assertEquals(InstallState.TransferredDataDiscarded, check())

        val installId = storedInstallId()
        assertNotEquals(referenceCopy, installId)
        assertNotEquals(settingsCopy, installId)
        assertEquals(mapOf(FakeSettingsStore.INSTALL_ID to installId), settingsStore.read())
        assertDiscarded()
        assertResets(1)
    }

    @Test
    fun missingNoBackupCopyDiscardsStoredData() {
        val settingsCopy = oldInstallId()
        storeData(installId = null, settingsId = settingsCopy)

        assertEquals(InstallState.TransferredDataDiscarded, check())

        val installId = storedInstallId()
        assertNotEquals(settingsCopy, installId)
        assertEquals(installId, settingsStore.read()[FakeSettingsStore.INSTALL_ID])
        assertDiscarded()
        assertResets(1)
    }

    @Test
    fun missingSettingsCopyKeepsStoredData() {
        val installId = oldInstallId()
        storeData(installId = installId, settingsId = null)

        assertEquals(InstallState.SettingsCopyRestored, check())

        assertEquals(installId, storedInstallId())
        assertResets(0)
        assertEquals(installId, settingsStore.read()[FakeSettingsStore.INSTALL_ID])
        assertTrue(databaseFile.isFile)
        assertTrue(pickedIcon.isFile)
        assertTrue(preImportCopy.isFile)
    }

    @Test
    fun bothMissingIsAFreshInstall() {
        storeData(installId = null, settingsId = null)

        assertEquals(InstallState.FreshInstall, check())

        assertEquals(storedInstallId(), settingsStore.read()[FakeSettingsStore.INSTALL_ID])
        assertResets(1)
        assertFalse(databaseFile.exists())
        assertFalse(onboardingPrefs.exists())
        assertTrue(pickedIcon.isFile)
    }

    @Test
    fun startAfterADiscardIsUnchanged() {
        storeData(installId = oldInstallId(), settingsId = oldInstallId())
        assertEquals(InstallState.TransferredDataDiscarded, check())
        val installId = storedInstallId()

        assertEquals(InstallState.Unchanged, check())

        assertEquals(installId, storedInstallId())
        assertEquals(installId, settingsStore.read()[FakeSettingsStore.INSTALL_ID])
    }

    @Test
    fun aStoreThatCannotBeResetLeavesNoInstallId() {
        storeData(installId = oldInstallId(), settingsId = oldInstallId())
        val broken = FakeStore("broken", failure = IllegalStateException("locked"))

        assertThrows(IllegalStateException::class.java) {
            runBlocking { newCheck(broken).run() }
        }

        check()
        assertFalse(databaseFile.exists())
        assertFalse(onboardingPrefs.exists())
        assertEquals(storedInstallId(), settingsStore.read()[FakeSettingsStore.INSTALL_ID])
    }

    private fun assertResets(times: Int) {
        assertEquals(
            listOf(times, times, times),
            listOf(settingsReset.resets, databaseReset.resets, prefsReset.resets),
        )
    }

    private fun check(): InstallState = runBlocking { newCheck().run() }

    private fun newCheck(vararg extraStores: ResettableStore) = InstallIdCheck(
        reference = InstallIdFile(noBackupDir),
        settings = settingsStore,
        storedData = StoredData(
            directories = listOf(filesDir, cacheDir, noBackupDir, databaseDir),
            kept = settingsFile,
        ),
        registry = InstallResetRegistry(setOf(settingsReset, databaseReset, prefsReset, *extraStores)),
    )

    private fun storeData(installId: String?, settingsId: String?) {
        databaseFile.plant()
        onboardingPrefs.plant()
        pickedIcon.plant()
        preImportCopy.plant()
        cachedImage.plant()
        installId?.let { installIdFile.plant(it) }
        settingsId?.let {
            settingsStore.write(
                mapOf(
                    FakeSettingsStore.THEME to "dark",
                    FakeSettingsStore.INSTALL_ID to it,
                ),
            )
        }
    }

    private fun assertDiscarded() {
        assertFalse(databaseFile.exists())
        assertFalse(onboardingPrefs.exists())
        assertFalse(pickedIcon.exists())
        assertFalse(preImportCopy.exists())
        assertFalse(cachedImage.exists())
        assertTrue(databaseDir.listFiles().isNullOrEmpty())
        assertEquals(listOf("datastore"), filesDir.list()?.toList())
    }

    private fun storedInstallId(): String = requireNotNull(
        installIdFile.takeIf { it.isFile }?.readText(),
    ) { "no install ID in ${installIdFile.name}" }

    private fun oldInstallId(): String = UUID.randomUUID().toString()

    private fun File.plant(text: String = "stored data") {
        parentFile?.mkdirs()
        writeText(text)
    }
}
