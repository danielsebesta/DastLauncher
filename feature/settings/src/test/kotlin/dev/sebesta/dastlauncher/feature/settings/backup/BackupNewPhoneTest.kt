package dev.sebesta.dastlauncher.feature.settings.backup

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.AppIndexStatus
import dev.sebesta.dastlauncher.core.model.AppProfile
import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.backup.BackupCodec
import dev.sebesta.dastlauncher.data.backup.BackupReady
import dev.sebesta.dastlauncher.data.backup.BackupSection
import dev.sebesta.dastlauncher.data.backup.ImportSummary
import dev.sebesta.dastlauncher.data.backup.SettingKey
import dev.sebesta.dastlauncher.data.icons.conversion.IconConversion
import dev.sebesta.dastlauncher.data.icons.resolve.PerAppIconChoice
import dev.sebesta.dastlauncher.data.icons.symbols.IconGlyphTintRole
import dev.sebesta.dastlauncher.feature.glance.DotMatrixClockOptions
import dev.sebesta.dastlauncher.feature.settings.backup.fakes.FakeIconChoices
import dev.sebesta.dastlauncher.feature.settings.onboarding.ui.PERSONAL_SERIAL
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class BackupNewPhoneTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun everythingSetOnTheOldPhoneArrivesOnTheNewOne() = runTest {
        val old = BridgeFixture(context)
        arrangeEverything(old)
        val fresh = BridgeFixture(context)

        restore(fileOf(old), into = fresh)

        val home = fresh.settingsRepo.home.first()
        assertFalse(home.showRail)
        assertFalse(home.showRailLettersOnHome)
        assertFalse(home.showSuggestions)
        assertTrue(home.sortWithinSectionByUsage)
        assertFalse(fresh.searchOptions.contacts.value)
        assertFalse(fresh.searchOptions.calculator.value)
        assertFalse(fresh.searchOptions.emptyFieldSuggestions.value)
        assertEquals(DOTS, fresh.glancePreferences.dotMatrix)
        assertTrue(fresh.bluetooth.enabled)
        assertEquals(setOf(AppEntryId(MAIL, MAIL_ACTIVITY, PERSONAL_SERIAL)), fresh.usageBreaker.flaggedApps.value)
        assertEquals(
            mapOf(
                AppEntryId(MAIL, MAIL_ACTIVITY, PERSONAL_SERIAL) to LETTERS,
                AppEntryId(CAMERA, CAMERA_ACTIVITY, PERSONAL_SERIAL) to INVERTED,
            ),
            fresh.iconChoices.state.value,
        )
    }

    @Test
    fun aGalleryPictureStaysOnItsPhoneAndIsKeptWhenIconsAreReplaced() = runTest {
        val old = BridgeFixture(context)
        arrangeEverything(old)
        val picked = AppEntryId(CAMERA, CAMERA_ACTIVITY, PERSONAL_SERIAL)
        old.iconChoices.state.value = old.iconChoices.state.value + (picked to PerAppIconChoice.PickedImage(true))
        val fresh = BridgeFixture(context)
        val own = AppEntryId(MAIL, MAIL_ACTIVITY, PERSONAL_SERIAL)
        fresh.iconChoices.state.value = mapOf(own to PerAppIconChoice.PickedImage(true))

        val file = fileOf(old)
        restore(file, into = fresh)

        assertFalse(file.contains("picked"))
        assertEquals(PerAppIconChoice.PickedImage(true), fresh.iconChoices.state.value[own])
        assertEquals(null, fresh.iconChoices.state.value[picked])
    }

    @Test
    fun anUnreadableIconLeavesTheIconsOfThisPhoneAlone() = runTest {
        val old = BridgeFixture(context)
        arrangeEverything(old)
        val document = BackupCodec.export(old.exportSource().exportRequest(writtenOn))
        val broken = document.layout.iconChoices.take(1).map { it.copy(notation = "garbage") }
        val file = BackupCodec.serialise(document.copy(layout = document.layout.copy(iconChoices = broken)))
        val fresh = BridgeFixture(context)
        val own = mapOf(AppEntryId(MAIL, MAIL_ACTIVITY, PERSONAL_SERIAL) to INVERTED)
        fresh.iconChoices.state.value = own

        val plan = planOn(fresh, file)
        fresh.applier().apply(plan)

        assertTrue(BackupSection.ICON_CHOICES in plan.invalidSections)
        assertEquals(own, fresh.iconChoices.state.value)
    }

    @Test
    fun pausesThatWereStillLoadingAreNotExportedAsNone() = runTest {
        val old = BridgeFixture(context)
        old.usageBreaker.notLoadedYet = setOf(AppEntryId(MAIL, MAIL_ACTIVITY, PERSONAL_SERIAL))

        val settings = BackupCodec.export(old.exportSource().exportRequest(writtenOn)).settings

        assertEquals(listOf("$MAIL/$MAIL_ACTIVITY/personal"), settings.lists[SettingKey.USAGE_BREAKER_APPS])
    }

    @Test
    fun anExportWaitsForTheAppListSoIconsAndPausesAreNotWrittenAsNone() = runTest {
        val old = BridgeFixture(context)
        arrangeEverything(old)
        val loaded = old.appIndex.current.value
        old.appIndex.current.value = AppIndex.Loading

        val export = async { BackupCodec.export(old.exportSource().exportRequest(writtenOn)) }
        runCurrent()
        assertFalse(export.isCompleted)
        old.appIndex.current.value = loaded

        val document = export.await()
        assertEquals(2, document.layout.iconChoices.size)
        assertEquals(1, document.settings.lists.getValue(SettingKey.USAGE_BREAKER_APPS).size)
    }

    @Test
    fun anExportFailsWhenTheAppListNeverLoads() = runTest {
        val old = BridgeFixture(context)
        old.appIndex.current.value = AppIndex.Loading.copy(status = AppIndexStatus.Unavailable)

        assertTrue(runCatching { old.exportSource().exportRequest(writtenOn) }.isFailure)
    }

    @Test
    fun undoingAnImportBringsTheTagsOfTheModesBack() = runTest {
        val phone = BridgeFixture(context)
        val car = LauncherMode(id = "car", name = "Car", nfcTagId = "04a1b2c3d4e5f6")
        phone.modesStore.replaceAll(listOf(car))

        restore(fileOf(BridgeFixture(context)), into = phone)
        assertTrue(phone.modesStore.modes.first().isEmpty())

        restore(requireNotNull(phone.undo.savedBytes).decodeToString(), into = phone)
        assertEquals(listOf(car), phone.modesStore.modes.first())
    }

    @Test
    fun aSectionMissingFromTheFileIsNamedInTheReport() = runTest {
        val file = fileOf(BridgeFixture(context)).replace("\"renames\"", "\"renamesOfAnotherApp\"")

        val plan = planOn(BridgeFixture(context), file)

        assertEquals(listOf(BackupSection.RENAMES), restoreReport(plan).invalidSections)
        assertEquals(null, plan.applied.renames)
    }

    @Test
    fun aCloneBesideAWorkProfileKeepsItsPausesAndIcons() = runTest {
        val clone = AppEntryId(MAIL, MAIL_ACTIVITY, CLONE_SERIAL)
        val old = BridgeFixture(context)
        arrangeEverything(old)
        val fresh = BridgeFixture(context)
        val index = fresh.appIndex.current.value
        val cloneProfile = AppProfile(serial = CLONE_SERIAL, kind = ProfileKind.Clone, isPaused = false)
        fresh.appIndex.current.value = index.copy(profiles = index.profiles + cloneProfile)
        fresh.usageBreaker.replaceFlagged(setOf(clone))
        fresh.iconChoices.state.value = mapOf(clone to INVERTED)

        restore(fileOf(old), into = fresh)

        assertTrue(clone in fresh.usageBreaker.flaggedApps.value)
        assertEquals(INVERTED, fresh.iconChoices.state.value[clone])
    }

    @Test
    fun aRefusedIconWriteRollsBackTheIconsAndTheSettings() = runTest {
        val old = BridgeFixture(context)
        arrangeEverything(old)
        val camera = AppEntryId(CAMERA, CAMERA_ACTIVITY, PERSONAL_SERIAL)
        val fresh = BridgeFixture(context)
        val before = mapOf(AppEntryId(MAIL, MAIL_ACTIVITY, PERSONAL_SERIAL) to INVERTED)
        val refusing = FakeIconChoices(initial = before, refuse = { it == camera })
        val applier = fresh.applierWith(refusing)
        val plan = planOn(fresh, fileOf(old))

        val failure = runCatching { applier.apply(plan) }

        assertTrue(failure.isFailure)
        assertEquals(before, refusing.state.value)
        assertTrue(fresh.settingsRepo.home.first().showRail)
        assertTrue(fresh.searchOptions.contacts.value)
    }

    @Test
    fun aFileWithoutTheNewValuesLeavesThemAlone() = runTest {
        val fresh = BridgeFixture(context)
        fresh.searchOptions.setContacts(false)
        fresh.settingsRepo.setShowRail(false)
        val old = BridgeFixture(context)
        val document = BackupCodec.export(old.exportSource().exportRequest(writtenOn))
        val withoutNewValues = document.settings.copy(
            flags = document.settings.flags - setOf(SettingKey.SEARCH_SOURCE_CONTACTS, SettingKey.RAIL_SHOWN),
        )
        val file = BackupCodec.serialise(document.copy(settings = withoutNewValues))

        restore(file, into = fresh)

        assertFalse(fresh.searchOptions.contacts.value)
        assertFalse(fresh.settingsRepo.home.first().showRail)
    }

    private suspend fun arrangeEverything(fixture: BridgeFixture) {
        fixture.arrangeLiveState()
        fixture.settingsRepo.setShowRail(false)
        fixture.settingsRepo.setShowRailLettersOnHome(false)
        fixture.settingsRepo.setUsageBasedHomeOrder(showSuggestions = false, sortWithinSectionByUsage = true)
        fixture.searchOptions.setContacts(false)
        fixture.searchOptions.setCalculator(false)
        fixture.searchOptions.setEmptyFieldSuggestions(false)
        fixture.glancePreferences.setDotMatrixOptions(DOTS)
        fixture.bluetooth.setEnabled(true)
        fixture.bluetooth.setPinnedAddress("00:11:22:33:44:55")
        fixture.usageBreaker.replaceFlagged(setOf(AppEntryId(MAIL, MAIL_ACTIVITY, PERSONAL_SERIAL)))
        fixture.iconChoices.state.value = mapOf(
            AppEntryId(MAIL, MAIL_ACTIVITY, PERSONAL_SERIAL) to LETTERS,
            AppEntryId(CAMERA, CAMERA_ACTIVITY, PERSONAL_SERIAL) to INVERTED,
            AppEntryId(MAIL, MAIL_ACTIVITY, UNKNOWN_SERIAL) to INVERTED,
        )
    }

    private suspend fun fileOf(fixture: BridgeFixture): String {
        val request = fixture.exportSource().exportRequest(writtenOn)
        return BackupCodec.serialise(BackupCodec.export(request))
    }

    private suspend fun planOn(fixture: BridgeFixture, file: String) = run {
        val ready = BackupCodec.parse(file.encodeToByteArray()) as BackupReady
        val request = fixture.importSource().importRequest(ready, BackupSection.entries.toSet())
        (BackupCodec.planImport(request) as ImportSummary).plan
    }

    private suspend fun restore(file: String, into: BridgeFixture) {
        assertFalse(file.contains("00:11:22:33:44:55"))
        into.applier().apply(planOn(into, file))
    }

    private fun BridgeFixture.applierWith(icons: FakeIconChoices): StoreBackupApplier {
        iconChoices.state.value = icons.state.value
        return applier(icons = IconChoiceBackupBridge(icons, appIndex))
    }

    private companion object {
        const val MAIL = "com.example.mail"
        const val MAIL_ACTIVITY = "com.example.mail.Main"
        const val CAMERA = "com.example.camera"
        const val CAMERA_ACTIVITY = "com.example.camera.Main"
        const val UNKNOWN_SERIAL = 77L
        const val CLONE_SERIAL = 8L
        val DOTS =
            DotMatrixClockOptions(brightnessPercent = 40, dotSizePercent = 90, showSeconds = true, showDate = true)
        val LETTERS = PerAppIconChoice.Monogram(
            "M",
            IconGlyphTintRole.Tertiary,
            IconConversion(glyphScalePercent = 120, outlinePercent = 30),
        )
        val INVERTED = PerAppIconChoice.ConvertedAppIcon(IconConversion(invert = true, backgroundTolerancePercent = 80))
    }
}
