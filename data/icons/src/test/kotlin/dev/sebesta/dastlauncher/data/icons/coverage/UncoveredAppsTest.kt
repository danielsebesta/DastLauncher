package dev.sebesta.dastlauncher.data.icons.coverage

import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.icons.resolve.IconPackCatalog
import dev.sebesta.dastlauncher.data.icons.resolve.PerAppIconChoice
import org.junit.Assert.assertEquals
import org.junit.Test

class UncoveredAppsTest {
    private val mail = AppEntryId("org.mail", "org.mail.Main", 0)
    private val workMail = mail.copy(profileSerial = 10)
    private val calendar = AppEntryId("org.calendar", "org.calendar.Main", 0)
    private val bare = IconPackCatalog("org.bare", drawableNames = setOf("star"), readable = false)
    private val outline = IconPackCatalog(
        packageName = "org.outline",
        items = listOf(IconPackCatalog.Item("ComponentInfo{org.mail/org.mail.Main}", "mail")),
        calendars = listOf(IconPackCatalog.Calendar("ComponentInfo{org.calendar/org.calendar.Main}", "day_")),
        drawableNames = setOf("mail", "day_7"),
        themed = true,
    )

    @Test
    fun mappingsFollowFallbackOrderAndTodaysCalendarDrawable() {
        val covered = check(bare, outline).among(listOf(mail, calendar), emptyMap())
        assertEquals(IconPackCoverage(true, emptySet()), covered)
        val missed = check(outline, day = 8).among(listOf(mail, calendar), emptyMap())
        assertEquals(setOf(calendar), missed.uncovered)
    }

    @Test
    fun aMissingResourceFallsThroughToTheNextPack() {
        val broken = outline.copy(packageName = "org.removed")
        assertEquals(setOf(mail), check(broken).among(listOf(mail), emptyMap()).uncovered)
        assertEquals(emptySet<AppEntryId>(), check(broken, outline).among(listOf(mail), emptyMap()).uncovered)
    }

    @Test
    fun unavailableAndDisabledThemedPacksDoNotClaimCoverage() {
        val source = check(bare.copy(installed = false), outline, themed = false)
        assertEquals(IconPackCoverage(false, emptySet()), source.among(listOf(mail), emptyMap()))
        assertEquals(setOf(mail), check(bare, outline, themed = false).among(listOf(mail), emptyMap()).uncovered)
    }

    @Test
    fun replacementsAreScopedToOneProfileAndBrokenChoicesRemainListed() {
        val chosen = PerAppIconChoice.PackDrawable("org.bare", "star", loads = true)
        val missing = chosen.copy(packPackage = "org.removed")
        val apps = listOf(mail, workMail)
        val choice = mapOf(mail to chosen, workMail to missing)
        assertEquals(setOf(workMail), check(bare).among(apps, choice).uncovered)
        val manual = mapOf(mail to PerAppIconChoice.AppIcon, workMail to PerAppIconChoice.PickedImage(loads = true))
        assertEquals(emptySet<AppEntryId>(), check(bare).among(apps, manual).uncovered)
    }

    private fun check(vararg packs: IconPackCatalog, day: Int = 7, themed: Boolean = true) =
        UncoveredApps(packs.toList(), themedIcons = themed, dayOfMonth = day) { pack, _ -> pack != "org.removed" }
}
