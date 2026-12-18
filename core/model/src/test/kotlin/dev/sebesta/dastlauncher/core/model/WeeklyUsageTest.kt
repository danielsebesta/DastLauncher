package dev.sebesta.dastlauncher.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WeeklyUsageTest {
    private val dayMs = 24L * 60L * 60L * 1000L
    private val start = 1_700_006_400_000L // arbitrary local-midnight-shaped boundary
    private val dayStarts = (0 until 7).map { start + it * dayMs }
    private val end = start + 7 * dayMs
    private val hour = 60L * 60L * 1000L

    private fun sample(
        day: Int,
        packageName: String,
        label: String? = packageName,
        profile: ProfileKind = ProfileKind.Personal,
        foregroundMillis: Long,
        launchCount: Int = 0,
    ) = DailyAppUsage(dayStarts[day], packageName, label, profile, foregroundMillis, launchCount)

    private fun input(
        samples: List<DailyAppUsage> = emptyList(),
        unlocks: List<Long> = emptyList(),
        hasAccess: Boolean = true,
    ) = WeeklyUsageInput(start, end, dayStarts, samples, unlocks, hasAccess)

    private fun report(
        samples: List<DailyAppUsage> = emptyList(),
        unlocks: List<Long> = emptyList(),
        topApps: Int = WeeklyUsageAggregator.DEFAULT_TOP_APPS,
    ): WeeklyUsageReport {
        val result = WeeklyUsageAggregator.aggregate(
            WeeklyUsagePreferences(enabled = true),
            input(samples, unlocks),
            topApps,
        )
        assertTrue(result is WeeklyUsageResult.Ready)
        return (result as WeeklyUsageResult.Ready).report
    }

    @Test
    fun optInDefaultsOffAndBlocksAggregation() {
        assertFalse(WeeklyUsagePreferences.Default.enabled)
        val result = WeeklyUsageAggregator.aggregate(
            WeeklyUsagePreferences.Default,
            input(listOf(sample(0, "com.example.a", foregroundMillis = hour))),
        )
        assertEquals(WeeklyUsageResult.Disabled, result)
    }

    @Test
    fun missingUsageAccessIsDistinctFromDisabled() {
        val result = WeeklyUsageAggregator.aggregate(
            WeeklyUsagePreferences(enabled = true),
            input(hasAccess = false),
        )
        assertEquals(WeeklyUsageResult.NoUsageAccess, result)
    }

    @Test
    fun aggregatesScreenTimeTopAppsAndUnlocks() {
        val report = report(
            samples = listOf(
                sample(0, "com.example.chat", "Chat", foregroundMillis = 2 * hour, launchCount = 10),
                sample(1, "com.example.chat", "Chat", foregroundMillis = hour, launchCount = 5),
                sample(1, "com.example.maps", "Maps", foregroundMillis = hour / 2, launchCount = 2),
            ),
            unlocks = listOf(start + hour, start + 2 * hour, start + dayMs + hour),
        )
        assertEquals(3 * hour + hour / 2, report.totalForegroundMillis)
        assertEquals(report.totalForegroundMillis / 7, report.averageDailyForegroundMillis)
        assertEquals(3, report.totalUnlocks)
        assertEquals(2, report.days[0].unlockCount)
        assertEquals(1, report.days[1].unlockCount)
        assertEquals(0, report.busiestDayIndex)
        val personal = report.sections.single()
        assertEquals(ProfileKind.Personal, personal.kind)
        assertEquals(listOf("Chat", "Maps"), personal.topApps.map { it.label })
        assertEquals(15, personal.topApps[0].launchCount)
        assertEquals(857, personal.topApps[0].sharePermille)
    }

    @Test
    fun privateSpaceNamesNeverAppearButTimeCountsUnattributed() {
        val report = report(
            samples = listOf(
                sample(0, "com.example.chat", "Chat", foregroundMillis = hour),
                sample(
                    0,
                    "com.secret.vault",
                    "Secret Vault",
                    profile = ProfileKind.Private,
                    foregroundMillis = 2 * hour,
                    launchCount = 9,
                ),
            ),
        )
        assertEquals(3 * hour, report.totalForegroundMillis)
        assertEquals(3 * hour, report.days[0].foregroundMillis)
        assertEquals(listOf(ProfileKind.Personal), report.sections.map { it.kind })
        val rendered = report.sections.flatMap { it.topApps }
            .joinToString { "${it.packageName} ${it.label} ${it.launchCount}" }
        assertFalse(rendered.contains("secret"))
        assertFalse(rendered.contains("Vault"))
        assertFalse(rendered.contains("9"))
        // Personal section total excludes Private Space time.
        assertEquals(hour, report.sections.single().totalForegroundMillis)
    }

    @Test
    fun privateInputToStringIsRedacted() {
        val text = sample(
            0,
            "com.secret.vault",
            "Secret Vault",
            profile = ProfileKind.Private,
            foregroundMillis = hour,
        ).toString()
        assertFalse(text.contains("secret"))
        assertFalse(text.contains("Vault"))
    }

    @Test
    fun workProfileIsSeparatedFromPersonal() {
        val report = report(
            samples = listOf(
                sample(0, "com.example.chat", "Chat", foregroundMillis = hour),
                sample(
                    0,
                    "com.example.chat",
                    "Chat (work)",
                    profile = ProfileKind.Work,
                    foregroundMillis = 3 * hour,
                ),
                sample(
                    0,
                    "com.example.clone",
                    "Clone",
                    profile = ProfileKind.Clone,
                    foregroundMillis = hour / 4,
                ),
            ),
        )
        assertEquals(
            listOf(ProfileKind.Personal, ProfileKind.Work, ProfileKind.Clone),
            report.sections.map { it.kind },
        )
        assertEquals(hour, report.sections[0].totalForegroundMillis)
        assertEquals(3 * hour, report.sections[1].totalForegroundMillis)
        assertEquals("Chat (work)", report.sections[1].topApps.single().label)
    }

    @Test
    fun emptyWeekIsEmptyReportNotError() {
        val report = report()
        assertTrue(report.isEmpty)
        assertEquals(0L, report.totalForegroundMillis)
        assertEquals(7, report.days.size)
        assertNull(report.busiestDayIndex)
        assertEquals(listOf(ProfileKind.Personal), report.sections.map { it.kind })
        assertTrue(report.sections.single().topApps.isEmpty())
    }

    @Test
    fun invalidSamplesAreDroppedAndForegroundClampedToDay() {
        val report = report(
            samples = listOf(
                sample(0, "com.example.a", "A", foregroundMillis = -5),
                sample(0, "  ", "Blank", foregroundMillis = hour),
                sample(0, "com.example.b", "B", foregroundMillis = 48 * hour),
                DailyAppUsage(start - dayMs, "com.example.c", "C", ProfileKind.Personal, hour),
            ),
        )
        assertEquals(dayMs, report.totalForegroundMillis)
        assertEquals(listOf("B"), report.sections.single().topApps.map { it.label })
    }

    @Test
    fun duplicateUnlockTimestampsAndOutOfWindowEventsAreIgnored() {
        val report = report(
            unlocks = listOf(
                start + hour,
                start + hour,
                start - 1,
                end,
                end + hour,
                start + 6 * dayMs + hour,
            ),
        )
        assertEquals(2, report.totalUnlocks)
        assertEquals(1, report.days[0].unlockCount)
        assertEquals(1, report.days[6].unlockCount)
    }

    @Test
    fun dstShortenedDayBucketsByGivenBoundaries() {
        val shortDayStarts = listOf(start, start + 23 * hour, start + 47 * hour)
        val shortEnd = start + 71 * hour
        val result = WeeklyUsageAggregator.aggregate(
            WeeklyUsagePreferences(enabled = true),
            WeeklyUsageInput(
                windowStartEpochMs = start,
                windowEndEpochMs = shortEnd,
                dayStartsEpochMs = shortDayStarts,
                samples = listOf(
                    DailyAppUsage(
                        shortDayStarts[1],
                        "com.example.a",
                        "A",
                        ProfileKind.Personal,
                        30 * hour,
                    ),
                ),
                unlockEpochMs = listOf(start + 23 * hour + 1),
                hasUsageAccess = true,
            ),
        )
        val report = (result as WeeklyUsageResult.Ready).report
        assertEquals(24 * hour, report.days[1].foregroundMillis)
        assertEquals(1, report.days[1].unlockCount)
        assertEquals(3, report.days.size)
    }

    @Test
    fun topAppsLimitIsClampedAndTiesBreakByLabel() {
        val samples = (1..25).map { index ->
            sample(0, "com.example.app$index", "App %02d".format(index), foregroundMillis = hour)
        }
        assertEquals(20, report(samples, topApps = 100).sections.single().topApps.size)
        assertEquals(1, report(samples, topApps = 0).sections.single().topApps.size)
        assertEquals(
            "App 01",
            report(samples).sections.single().topApps.first().label,
        )
    }

    @Test
    fun labelsAreSanitisedWithPackageFallback() {
        val report = report(
            samples = listOf(
                sample(0, "com.example.a", "  Evil\u202E  App\nName  ", foregroundMillis = hour),
                sample(0, "com.example.b", null, foregroundMillis = hour / 2),
                sample(0, "com.example.c", "\u0001\u0002", foregroundMillis = hour / 4),
            ),
        )
        assertEquals(
            listOf("Evil AppName", "com.example.b", "com.example.c"),
            report.sections.single().topApps.map { it.label },
        )
    }
}
