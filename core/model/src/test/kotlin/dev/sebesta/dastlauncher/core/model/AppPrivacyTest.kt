package dev.sebesta.dastlauncher.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AppPrivacyTest {
    private val dayMs = 24L * 60L * 60L * 1000L
    private val now = 1_700_000_000_000L

    private fun grant(name: String, granted: Boolean, runtime: Boolean = true) =
        PermissionGrant("android.permission.$name", granted, runtime)

    private fun app(
        packageName: String,
        label: String? = packageName,
        profile: ProfileKind = ProfileKind.Personal,
        isSystemApp: Boolean = false,
        permissions: List<PermissionGrant> = emptyList(),
        lastUsedDaysAgo: Long? = 1,
        installedDaysAgo: Long = 400,
        sizeBytes: Long = 10L * 1024L * 1024L,
        isArchived: Boolean = false,
        isDefaultHandler: Boolean = false,
        isDeviceAdmin: Boolean = false,
        hasEnabledAccessibilityService: Boolean = false,
    ) = AppPrivacyInput(
        packageName = packageName,
        label = label,
        profile = profile,
        isSystemApp = isSystemApp,
        permissions = permissions,
        lastUsedEpochMs = lastUsedDaysAgo?.let { now - it * dayMs },
        firstInstallEpochMs = now - installedDaysAgo * dayMs,
        sizeBytes = sizeBytes,
        isArchived = isArchived,
        isDefaultHandler = isDefaultHandler,
        isDeviceAdmin = isDeviceAdmin,
        hasEnabledAccessibilityService = hasEnabledAccessibilityService,
    )

    @Test
    fun permissionCategoriesMapKnownNamesOnly() {
        assertEquals(
            PermissionCategory.Location,
            PermissionCategory.fromPermissionName("android.permission.ACCESS_FINE_LOCATION"),
        )
        assertEquals(
            PermissionCategory.Microphone,
            PermissionCategory.fromPermissionName("android.permission.RECORD_AUDIO"),
        )
        assertEquals(
            PermissionCategory.Other,
            PermissionCategory.fromPermissionName("com.example.permission.CAMERA"),
        )
        assertEquals(
            PermissionCategory.Other,
            PermissionCategory.fromPermissionName("android.permission.INTERNET"),
        )
        assertTrue(PermissionCategory.Camera.isSensitive)
        assertFalse(PermissionCategory.Notifications.isSensitive)
    }

    @Test
    fun permissionSummaryCountsRuntimeGrantsOnly() {
        val overview = AppPrivacyAnalyzer.analyze(
            listOf(
                app(
                    "com.example.chat",
                    "Chat",
                    permissions = listOf(
                        grant("CAMERA", granted = true),
                        grant("RECORD_AUDIO", granted = false),
                        grant("ACCESS_FINE_LOCATION", granted = true),
                        grant("POST_NOTIFICATIONS", granted = true),
                        grant("INTERNET", granted = true, runtime = false),
                        grant("CAMERA", granted = true),
                    ),
                ),
            ),
            now,
        )
        val entry = overview.sections.single().entries.single()
        assertEquals(4, entry.permissions.requestedRuntimeCount)
        assertEquals(3, entry.permissions.grantedRuntimeCount)
        assertEquals(
            listOf(PermissionCategory.Location, PermissionCategory.Camera),
            entry.permissions.grantedSensitiveCategories,
        )
        assertEquals(1, overview.appsWithSensitiveGrants)
    }

    @Test
    fun longUnusedAndNeverUsedDetection() {
        val overview = AppPrivacyAnalyzer.analyze(
            listOf(
                app("com.example.recent", "Recent", lastUsedDaysAgo = 10),
                app("com.example.stale", "Stale", lastUsedDaysAgo = 120),
                app(
                    "com.example.never",
                    "Never",
                    lastUsedDaysAgo = null,
                    installedDaysAgo = 200,
                ),
                app(
                    "com.example.fresh",
                    "Fresh",
                    lastUsedDaysAgo = null,
                    installedDaysAgo = 5,
                ),
            ),
            now,
        )
        val byLabel = overview.sections.single().entries.associateBy { it.label }
        assertNull(byLabel.getValue("Recent").unusedReason)
        assertEquals(UnusedReason.LongUnused, byLabel.getValue("Stale").unusedReason)
        assertEquals(120L, byLabel.getValue("Stale").unusedDays)
        assertEquals(UnusedReason.NeverUsed, byLabel.getValue("Never").unusedReason)
        assertEquals(200L, byLabel.getValue("Never").unusedDays)
        assertNull(byLabel.getValue("Fresh").unusedReason)
        assertEquals(2, overview.longUnusedCount)
    }

    @Test
    fun thresholdIsClamped() {
        val apps = listOf(app("com.example.a", "A", lastUsedDaysAgo = 45))
        assertEquals(
            30,
            AppPrivacyAnalyzer.analyze(apps, now, unusedThresholdDays = 1).unusedThresholdDays,
        )
        assertEquals(
            365,
            AppPrivacyAnalyzer.analyze(apps, now, unusedThresholdDays = 10_000)
                .unusedThresholdDays,
        )
        assertTrue(
            AppPrivacyAnalyzer.analyze(apps, now, unusedThresholdDays = 30)
                .sections.single().entries.single().isLongUnused,
        )
        assertFalse(
            AppPrivacyAnalyzer.analyze(apps, now, unusedThresholdDays = 90)
                .sections.single().entries.single().isLongUnused,
        )
    }

    @Test
    fun archiveCandidatesExcludeProtectedApps() {
        val stale = 180L
        val overview = AppPrivacyAnalyzer.analyze(
            listOf(
                app("com.example.plain", "Plain", lastUsedDaysAgo = stale),
                app("com.example.system", "System", isSystemApp = true, lastUsedDaysAgo = stale),
                app(
                    "com.example.work",
                    "Work",
                    profile = ProfileKind.Work,
                    lastUsedDaysAgo = stale,
                ),
                app("com.example.archived", "Archived", isArchived = true, lastUsedDaysAgo = stale),
                app(
                    "com.example.browser",
                    "Browser",
                    isDefaultHandler = true,
                    lastUsedDaysAgo = stale,
                ),
                app("com.example.admin", "Admin", isDeviceAdmin = true, lastUsedDaysAgo = stale),
                app(
                    "com.example.a11y",
                    "A11y",
                    hasEnabledAccessibilityService = true,
                    lastUsedDaysAgo = stale,
                ),
                app("com.example.recentbig", "RecentBig", lastUsedDaysAgo = 1, sizeBytes = Long.MAX_VALUE / 4),
            ),
            now,
        )
        assertEquals(
            listOf("Plain"),
            overview.archiveCandidates.map { it.entry.label },
        )
        assertTrue(overview.archiveCandidates.single().requiresUserConfirmation)
        // Protected apps are still listed as long-unused, just not candidates.
        assertEquals(7, overview.longUnusedCount)
        assertEquals(8, overview.totalAppCount)
    }

    @Test
    fun privateSpaceAppsAreInvisibleIncludingCounts() {
        val overview = AppPrivacyAnalyzer.analyze(
            listOf(
                app("com.example.chat", "Chat"),
                app(
                    "com.secret.vault",
                    "Secret Vault",
                    profile = ProfileKind.Private,
                    lastUsedDaysAgo = 500,
                    permissions = listOf(grant("CAMERA", granted = true)),
                ),
            ),
            now,
        )
        assertEquals(1, overview.totalAppCount)
        assertEquals(0, overview.longUnusedCount)
        assertEquals(0, overview.appsWithSensitiveGrants)
        assertTrue(overview.archiveCandidates.isEmpty())
        assertEquals(listOf(ProfileKind.Personal), overview.sections.map { it.kind })
        val rendered = overview.sections.flatMap { it.entries }
            .joinToString { "${it.packageName} ${it.label}" }
        assertFalse(rendered.contains("secret"))
        assertFalse(rendered.contains("Vault"))
    }

    @Test
    fun privateInputToStringIsRedacted() {
        val text = app(
            "com.secret.vault",
            "Secret Vault",
            profile = ProfileKind.Private,
        ).toString()
        assertFalse(text.contains("secret"))
        assertFalse(text.contains("Vault"))
    }

    @Test
    fun workProfileListedSeparatelyAndNeverCandidate() {
        val overview = AppPrivacyAnalyzer.analyze(
            listOf(
                app("com.example.chat", "Chat"),
                app(
                    "com.example.mail",
                    "Mail (work)",
                    profile = ProfileKind.Work,
                    lastUsedDaysAgo = 300,
                ),
            ),
            now,
        )
        assertEquals(
            listOf(ProfileKind.Personal, ProfileKind.Work),
            overview.sections.map { it.kind },
        )
        assertTrue(overview.archiveCandidates.isEmpty())
        assertEquals(1, overview.longUnusedCount)
    }

    @Test
    fun candidatesSortedByUnusedThenSizeWithReclaimableTotal() {
        val mib = 1024L * 1024L
        val overview = AppPrivacyAnalyzer.analyze(
            listOf(
                app("com.example.a", "A", lastUsedDaysAgo = 100, sizeBytes = 500 * mib),
                app("com.example.b", "B", lastUsedDaysAgo = 300, sizeBytes = 10 * mib),
                app("com.example.c", "C", lastUsedDaysAgo = 300, sizeBytes = 250 * mib),
            ),
            now,
        )
        assertEquals(
            listOf("C", "B", "A"),
            overview.archiveCandidates.map { it.entry.label },
        )
        assertEquals(760 * mib, overview.candidateSizeBytes)
        assertTrue(overview.archiveCandidates[0].isLarge)
        assertFalse(overview.archiveCandidates[1].isLarge)
    }

    @Test
    fun entriesSortedBySensitiveGrantsThenUnused() {
        val overview = AppPrivacyAnalyzer.analyze(
            listOf(
                app("com.example.plain", "Plain", lastUsedDaysAgo = 300),
                app(
                    "com.example.spy",
                    "Spy",
                    lastUsedDaysAgo = 1,
                    permissions = listOf(
                        grant("CAMERA", granted = true),
                        grant("RECORD_AUDIO", granted = true),
                    ),
                ),
                app(
                    "com.example.loc",
                    "Loc",
                    lastUsedDaysAgo = 200,
                    permissions = listOf(grant("ACCESS_FINE_LOCATION", granted = true)),
                ),
            ),
            now,
        )
        assertEquals(
            listOf("Spy", "Loc", "Plain"),
            overview.sections.single().entries.map { it.label },
        )
    }

    @Test
    fun futureTimestampsAndNegativeSizesAreClamped() {
        val overview = AppPrivacyAnalyzer.analyze(
            listOf(
                AppPrivacyInput(
                    packageName = "com.example.future",
                    label = "Future",
                    profile = ProfileKind.Personal,
                    isSystemApp = false,
                    permissions = emptyList(),
                    lastUsedEpochMs = now + 30 * dayMs,
                    firstInstallEpochMs = now + dayMs,
                    sizeBytes = -42,
                ),
            ),
            now,
        )
        val entry = overview.sections.single().entries.single()
        assertEquals(0L, entry.unusedDays)
        assertNull(entry.unusedReason)
        assertEquals(0L, entry.sizeBytes)
    }

    @Test
    fun duplicatesAndBlankPackagesAreDroppedAndEmptyIsEmpty() {
        val overview = AppPrivacyAnalyzer.analyze(
            listOf(
                app("com.example.a", "A"),
                app("com.example.a", "A again"),
                app("  ", "Blank"),
            ),
            now,
        )
        assertEquals(1, overview.totalAppCount)
        assertTrue(AppPrivacyAnalyzer.analyze(emptyList(), now).isEmpty)
    }

    @Test
    fun labelsAreSanitisedWithPackageFallback() {
        val overview = AppPrivacyAnalyzer.analyze(
            listOf(
                app("com.example.a", "  Evil\u202E  App\nName  "),
                app("com.example.b", null),
            ),
            now,
        )
        assertEquals(
            setOf("Evil AppName", "com.example.b"),
            overview.sections.single().entries.map { it.label }.toSet(),
        )
    }
}
