package dev.sebesta.dastlauncher.data.backup

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupIconRestoreTest {
    private val mail = AppReference("com.example.mail", "Main", ProfileKind.PERSONAL)
    private val maps = AppReference("com.example.maps", "Main", ProfileKind.PERSONAL)

    private fun planOf(vararg choices: IconChoice): ImportPlan = requirePlan(
        BackupCodec.planImport(
            ImportRequest(
                ready = BackupReady(document(iconChoices = choices.toList()), emptySet()),
                device = DeviceSnapshot(
                    appIndexLoaded = true,
                    installedApps = installed(mail, maps),
                    installedIconPacks = setOf("com.example.pack"),
                    workProfilePresent = false,
                    iconNotations = IconNotationReader(::read),
                ),
                currentSettings = BackupSettings(),
                currentWebSearch = document().webSearch,
                currentLayout = BackupLayout(),
                currentUsage = emptyList(),
                selectedSections = BackupSection.entries.toSet(),
            ),
        ),
    )

    private fun read(notation: String): IconNotation? = when {
        notation == "letters" -> IconNotation()
        notation.startsWith("pack:") -> IconNotation(packPackage = notation.removePrefix("pack:"))
        else -> null
    }

    @Test
    fun aNotationThatCannotBeReadClosesTheSectionInsteadOfClearingIt() {
        val plan = planOf(IconChoice(mail, "", "", "letters"), IconChoice(maps, "", "", "garbage"))

        assertNull(plan.applied.iconChoices)
        assertTrue(BackupSection.ICON_CHOICES in plan.invalidSections)
    }

    @Test
    fun anUnreadableNotationIsNotReplacedByThePackIconBesideIt() {
        val plan = planOf(IconChoice(mail, "com.example.pack", "inbox", "garbage"))

        assertNull(plan.applied.iconChoices)
        assertTrue(BackupSection.ICON_CHOICES in plan.invalidSections)
    }

    @Test
    fun aPackNamedOnlyInTheNotationIsCheckedToo() {
        val known = IconChoice(mail, "", "", "pack:com.example.pack")

        val plan = planOf(known, IconChoice(maps, "", "", "pack:com.example.missing"))

        assertEquals(listOf(known), plan.applied.iconChoices)
        assertEquals(
            listOf(SkippedItem(BackupSection.ICON_CHOICES, SkipReason.MISSING_ICON_PACK, "com.example.missing")),
            plan.skipped,
        )
    }

    @Test
    fun anOlderRecordWithPackAndNameStaysReadable() {
        val older = IconChoice(mail, "com.example.pack", "inbox", null)

        assertEquals(listOf(older), planOf(older).applied.iconChoices)
    }
}
