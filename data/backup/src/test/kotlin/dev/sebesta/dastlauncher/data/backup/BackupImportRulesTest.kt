package dev.sebesta.dastlauncher.data.backup

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupImportRulesTest {
    @Test
    fun emptyOrUnloadedAppListIsRefused() {
        val file = document(favourites = listOf(Favourite(ref("com.example.mail"), 0)))

        val empty = plan(file, apps = emptyList(), loaded = true)
        val unloaded = plan(file, apps = installed(ref("com.example.mail")), loaded = false)

        assertEquals(BackupCodec.APP_LIST_NOT_LOADED, (empty as ImportRefused).reason.message)
        assertEquals(ImportRefusal.APP_LIST_NOT_LOADED, (unloaded as ImportRefused).reason)
    }

    @Test
    fun missingAppsAreSkippedUntilALaterImport() {
        val names = listOf("one", "two", "three", "four", "five").map { "com.example.$it" }
        val favourites = names.mapIndexed { index, name -> Favourite(ref(name), index) }
        val file = document(favourites = favourites)
        val other = installed(ref("com.example.other"))

        val first = requirePlan(plan(file, other))
        val second = requirePlan(plan(file, other + installed(ref("com.example.one"))))

        assertEquals(names.toSet(), first.skipped.map { it.packageName }.toSet())
        assertEquals(names.size, first.counts.missingApps)
        assertTrue(first.warnings.contains(BackupCodec.MAY_STILL_BE_INSTALLING))
        assertEquals(emptyList<Favourite>(), first.applied.favourites)
        assertEquals(listOf("com.example.one"), second.applied.favourites?.map { it.app.packageName })
        assertEquals(names.size - 1, second.counts.missingApps)
    }

    @Test
    fun missingIconPacksAreSkipped() {
        val mail = ref("com.example.mail", ".Inbox")
        val file = document(
            favourites = listOf(Favourite(mail, 0)),
            iconChoices = listOf(IconChoice(mail, "com.example.icons", "inbox")),
        )
        val summary = requirePlan(plan(file, installed(mail, ref("com.example.other"))))

        assertEquals(listOf(mail), summary.applied.favourites?.map { it.app })
        assertEquals(emptyList<IconChoice>(), summary.applied.iconChoices)
        assertEquals(1, summary.counts.missingIconPacks)
        assertEquals(SkipReason.MISSING_ICON_PACK, summary.skipped.single().reason)
    }

    @Test
    fun workItemsAreSkippedWhenThePhoneHasNoWorkProfile() {
        val personal = ref("com.example.mail")
        val work = ref("com.example.work", profileKind = ProfileKind.WORK)
        val file = document(favourites = listOf(Favourite(personal, 0), Favourite(work, 1)))
        val skipped = requirePlan(
            plan(file, installed(personal, work), workProfile = false),
        )
        val kept = requirePlan(
            plan(file, installed(personal, work), workProfile = true),
        )

        assertEquals(listOf(personal), skipped.applied.favourites?.map { it.app })
        assertEquals(1, skipped.counts.missingWorkProfiles)
        assertEquals(0, skipped.counts.missingApps)
        assertEquals(listOf(personal, work), kept.applied.favourites?.map { it.app })
    }

    @Test
    fun fewerThanHalfInstalledWarns() {
        val favourites = listOf(
            Favourite(ref("com.example.kept"), 0),
            Favourite(ref("com.example.missing"), 1),
            Favourite(ref("com.example.absent"), 2),
        )
        val summary = requirePlan(
            plan(document(favourites = favourites), installed(ref("com.example.kept"))),
        )

        assertTrue(summary.warnings.contains(BackupCodec.MAY_STILL_BE_INSTALLING))
    }

    @Test
    fun halfInstalledDoesNotWarn() {
        val favourites = listOf(Favourite(ref("com.example.kept"), 0), Favourite(ref("com.example.missing"), 1))
        val summary = requirePlan(plan(document(favourites = favourites), installed(ref("com.example.kept"))))

        assertTrue(summary.warnings.isEmpty())
    }

    @Test
    fun anUncheckedSectionIsNotApplied() {
        val mail = ref("com.example.mail")
        val file = document(
            favourites = listOf(Favourite(mail, 0)),
            renames = listOf(AppRename(mail, "Post")),
        )
        val summary = requirePlan(
            plan(
                file,
                installed(mail),
                selected = BackupSection.entries.toSet() - BackupSection.FAVOURITES_AND_FOLDERS,
            ),
        )

        assertNull(summary.applied.favourites)
        assertNull(summary.applied.folders)
        assertEquals("Post", summary.applied.renames?.single()?.label)
    }

    @Test
    fun importTurnsSearchAndLabelsBackOn() {
        val file = document(
            settings = BackupSettings(
                flags = mapOf(
                    SettingKey.GLANCE_SEARCH_BUTTON to false,
                    SettingKey.SHOW_ICONS to false,
                    SettingKey.SHOW_LABELS to false,
                ),
                choices = mapOf(
                    SettingKey.GESTURE_SWIPE_UP to SettingKey.NOTHING,
                    SettingKey.GESTURE_SWIPE_DOWN to SettingKey.NOTHING,
                    SettingKey.GESTURE_DOUBLE_TAP to SettingKey.NOTHING,
                    SettingKey.GESTURE_LONG_PRESS to SettingKey.NOTHING,
                    SettingKey.GESTURE_HOME_WHILE_HOME to SettingKey.NOTHING,
                ),
            ),
        )
        val summary = requirePlan(plan(file, installed(ref("com.example.other"))))
        val settings = summary.applied.settings

        assertEquals(true, settings?.flags?.getValue(SettingKey.GLANCE_SEARCH_BUTTON))
        assertEquals(true, settings?.flags?.getValue(SettingKey.SHOW_LABELS))
        assertTrue(summary.extras.repairs.contains(BackupCodec.REPAIR_SEARCH_BUTTON))
        assertTrue(summary.extras.repairs.contains(BackupCodec.REPAIR_LABELS))
    }
}
