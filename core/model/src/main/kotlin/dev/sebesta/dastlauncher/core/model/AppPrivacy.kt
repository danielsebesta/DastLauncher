package dev.sebesta.dastlauncher.core.model

/*
 * App privacy overview (queue point 21b): per-app permission summary,
 * long-unused detection and archive candidates, from read-only system data.
 *
 * Privacy and safety contract, enforced by construction:
 * - Read-only. This model only *describes* apps and candidates; it contains
 *   no delete, archive, disable or permission-revoke operation, and every
 *   candidate carries [ArchiveCandidate.requiresUserConfirmation] = true.
 *   Acting on a candidate is a separate, user-confirmed step in system UI.
 * - Private Space apps are excluded entirely: not listed, not counted, not
 *   candidates. The overview must not reveal what is inside Private Space.
 * - Work-profile apps are listed in their own section but are never archive
 *   candidates: they may be admin-managed, so the launcher must not suggest
 *   removing them.
 * - Nothing here is serialisable and nothing may be written to backup or
 *   logs. Inputs must not be logged; [AppPrivacyInput.toString] redacts
 *   Private Space identity as a second line of defence.
 *
 * The Android layer (not in this patch) fills [AppPrivacyInput] from
 * `PackageManager` requested/granted permissions, `UsageStatsManager`
 * last-used times and storage stats. Settings deep links are described by
 * [AppSettingsDestination] only; building the actual intents belongs to the
 * Android layer (see DESIGN.md in the patch folder).
 */

/** Coarse permission grouping for display; unknown permissions stay [Other]. */
enum class PermissionCategory {
    Location,
    Camera,
    Microphone,
    Contacts,
    Calendar,
    Sms,
    CallLog,
    Phone,
    StorageMedia,
    Notifications,
    NearbyDevices,
    BodySensors,
    ActivityRecognition,
    Other,
    ;

    /** Categories whose grant is worth surfacing first in the overview. */
    val isSensitive: Boolean
        get() = this in SENSITIVE

    companion object {
        private val SENSITIVE = setOf(
            Location,
            Camera,
            Microphone,
            Contacts,
            Calendar,
            Sms,
            CallLog,
            BodySensors,
        )

        /**
         * Maps a platform permission name to a category. Only well-known
         * `android.permission.*` names are mapped; anything else (including
         * app-defined permissions) is [Other], never guessed from substrings.
         */
        fun fromPermissionName(permissionName: String): PermissionCategory =
            BY_NAME[permissionName.trim()] ?: Other

        private val BY_NAME: Map<String, PermissionCategory> = buildMap {
            fun put(category: PermissionCategory, vararg names: String) {
                for (name in names) put("android.permission.$name", category)
            }
            put(
                Location,
                "ACCESS_FINE_LOCATION",
                "ACCESS_COARSE_LOCATION",
                "ACCESS_BACKGROUND_LOCATION",
                "ACCESS_MEDIA_LOCATION",
            )
            put(Camera, "CAMERA")
            put(Microphone, "RECORD_AUDIO")
            put(Contacts, "READ_CONTACTS", "WRITE_CONTACTS", "GET_ACCOUNTS")
            put(Calendar, "READ_CALENDAR", "WRITE_CALENDAR")
            put(
                Sms,
                "SEND_SMS",
                "RECEIVE_SMS",
                "READ_SMS",
                "RECEIVE_WAP_PUSH",
                "RECEIVE_MMS",
            )
            put(CallLog, "READ_CALL_LOG", "WRITE_CALL_LOG", "PROCESS_OUTGOING_CALLS")
            put(
                Phone,
                "READ_PHONE_STATE",
                "CALL_PHONE",
                "READ_PHONE_NUMBERS",
                "ANSWER_PHONE_CALLS",
                "USE_SIP",
                "ADD_VOICEMAIL",
            )
            put(
                StorageMedia,
                "READ_EXTERNAL_STORAGE",
                "WRITE_EXTERNAL_STORAGE",
                "READ_MEDIA_IMAGES",
                "READ_MEDIA_VIDEO",
                "READ_MEDIA_AUDIO",
                "READ_MEDIA_VISUAL_USER_SELECTED",
            )
            put(Notifications, "POST_NOTIFICATIONS")
            put(
                NearbyDevices,
                "BLUETOOTH_CONNECT",
                "BLUETOOTH_SCAN",
                "BLUETOOTH_ADVERTISE",
                "NEARBY_WIFI_DEVICES",
                "UWB_RANGING",
            )
            put(BodySensors, "BODY_SENSORS", "BODY_SENSORS_BACKGROUND")
            put(ActivityRecognition, "ACTIVITY_RECOGNITION")
        }
    }
}

/** One requested permission and whether it is currently granted. */
data class PermissionGrant(
    val permissionName: String,
    val granted: Boolean,
    /** Runtime ("dangerous") permissions only; normal ones are not summarised. */
    val isRuntime: Boolean,
) {
    val category: PermissionCategory
        get() = PermissionCategory.fromPermissionName(permissionName)
}

/**
 * Read-only snapshot of one installed app. Timestamps are epoch millis;
 * [lastUsedEpochMs] is null when usage stats have no record of the app.
 */
class AppPrivacyInput(
    val packageName: String,
    val label: String?,
    val profile: ProfileKind,
    val isSystemApp: Boolean,
    val permissions: List<PermissionGrant>,
    val lastUsedEpochMs: Long?,
    val firstInstallEpochMs: Long,
    val sizeBytes: Long = 0L,
    val isArchived: Boolean = false,
    /** Default handler for something (browser, dialer, home, ...). */
    val isDefaultHandler: Boolean = false,
    val isDeviceAdmin: Boolean = false,
    val hasEnabledAccessibilityService: Boolean = false,
) {
    override fun toString(): String =
        if (profile == ProfileKind.Private) {
            "AppPrivacyInput(private)"
        } else {
            "AppPrivacyInput(packageName=$packageName, profile=$profile)"
        }
}

/** Permission summary for one app: runtime permissions only. */
data class PermissionSummary(
    val requestedRuntimeCount: Int,
    val grantedRuntimeCount: Int,
    /** Granted sensitive categories, in [PermissionCategory] declaration order. */
    val grantedSensitiveCategories: List<PermissionCategory>,
    /** All granted runtime categories, in declaration order. */
    val grantedCategories: List<PermissionCategory>,
)

enum class UnusedReason {
    /** Used before, but not within the threshold. */
    LongUnused,

    /** No usage record and installed longer than the threshold ago. */
    NeverUsed,
}

data class AppPrivacyEntry(
    val packageName: String,
    val label: String,
    val profile: ProfileKind,
    val isSystemApp: Boolean,
    val permissions: PermissionSummary,
    /** Whole days since last use (or since install when never used), >= 0. */
    val unusedDays: Long,
    val unusedReason: UnusedReason?,
    val sizeBytes: Long,
    val isArchived: Boolean,
) {
    val isLongUnused: Boolean
        get() = unusedReason != null
}

/**
 * An app the overview may *suggest* archiving. Suggestion only: acting on it
 * always needs explicit user confirmation in system UI, never a silent
 * delete/archive from the launcher.
 */
data class ArchiveCandidate(
    val entry: AppPrivacyEntry,
    val reasons: List<UnusedReason>,
    /** Large apps are worth surfacing first; size alone never qualifies. */
    val isLarge: Boolean,
) {
    val requiresUserConfirmation: Boolean = true
}

/** Where a tap in the overview may lead; intents are built by the Android layer. */
enum class AppSettingsDestination {
    /** System app-info page for this package in this profile. */
    AppDetails,

    /** System usage-access settings (needed for last-used times). */
    UsageAccess,
}

data class AppPrivacyOverview(
    val unusedThresholdDays: Int,
    /** Personal, then Work, then Clone; Private never appears. */
    val sections: List<ProfilePrivacySection>,
    val archiveCandidates: List<ArchiveCandidate>,
    val totalAppCount: Int,
    val appsWithSensitiveGrants: Int,
    val longUnusedCount: Int,
    /** Sum of candidate sizes: an upper bound, archiving keeps user data. */
    val candidateSizeBytes: Long,
) {
    val isEmpty: Boolean
        get() = totalAppCount == 0
}

data class ProfilePrivacySection(
    val kind: ProfileKind,
    /** Most sensitive grants first, then longest unused, then label. */
    val entries: List<AppPrivacyEntry>,
)

object AppPrivacyAnalyzer {
    const val DEFAULT_UNUSED_THRESHOLD_DAYS: Int = 90
    const val MIN_UNUSED_THRESHOLD_DAYS: Int = 30
    const val MAX_UNUSED_THRESHOLD_DAYS: Int = 365

    /** At or above this size a candidate is flagged large (200 MiB). */
    const val LARGE_APP_BYTES: Long = 200L * 1024L * 1024L

    /** Bounds on input size so analysis work stays trivial. */
    const val MAX_APPS: Int = 2_000
    const val MAX_PERMISSIONS_PER_APP: Int = 200
    const val MAX_LABEL_CHARS: Int = 80

    private const val MILLIS_PER_DAY: Long = 24L * 60L * 60L * 1000L

    fun analyze(
        apps: List<AppPrivacyInput>,
        nowEpochMs: Long,
        unusedThresholdDays: Int = DEFAULT_UNUSED_THRESHOLD_DAYS,
    ): AppPrivacyOverview {
        val threshold = unusedThresholdDays
            .coerceIn(MIN_UNUSED_THRESHOLD_DAYS, MAX_UNUSED_THRESHOLD_DAYS)

        val entries = ArrayList<AppPrivacyEntry>()
        val candidates = ArrayList<ArchiveCandidate>()

        // Private Space is invisible to the overview, including counts.
        apps.take(MAX_APPS)
            .filter { it.profile != ProfileKind.Private }
            .map { it to it.packageName.trim() }
            .filter { (_, packageName) -> packageName.isNotEmpty() }
            .distinctBy { (app, packageName) -> app.profile to packageName }
            .forEach { (app, packageName) ->
                val entry = toEntry(app, packageName, nowEpochMs, threshold)
                entries += entry
                if (isArchiveCandidate(app, entry)) {
                    candidates += ArchiveCandidate(
                        entry = entry,
                        reasons = listOfNotNull(entry.unusedReason),
                        isLarge = entry.sizeBytes >= LARGE_APP_BYTES,
                    )
                }
            }

        val entryOrder = compareByDescending<AppPrivacyEntry> {
            it.permissions.grantedSensitiveCategories.size
        }.thenByDescending { it.unusedDays }
            .thenBy { it.label.lowercase() }
            .thenBy { it.packageName }

        val sections = listOf(ProfileKind.Personal, ProfileKind.Work, ProfileKind.Clone)
            .mapNotNull { kind ->
                val inProfile = entries.filter { it.profile == kind }.sortedWith(entryOrder)
                if (inProfile.isEmpty()) null else ProfilePrivacySection(kind, inProfile)
            }

        val sortedCandidates = candidates.sortedWith(
            compareByDescending<ArchiveCandidate> { it.entry.unusedDays }
                .thenByDescending { it.entry.sizeBytes }
                .thenBy { it.entry.label.lowercase() }
                .thenBy { it.entry.packageName },
        )

        return AppPrivacyOverview(
            unusedThresholdDays = threshold,
            sections = sections,
            archiveCandidates = sortedCandidates,
            totalAppCount = entries.size,
            appsWithSensitiveGrants = entries.count {
                it.permissions.grantedSensitiveCategories.isNotEmpty()
            },
            longUnusedCount = entries.count { it.isLongUnused },
            candidateSizeBytes = sortedCandidates.sumOf { it.entry.sizeBytes },
        )
    }

    private fun toEntry(
        app: AppPrivacyInput,
        packageName: String,
        nowEpochMs: Long,
        thresholdDays: Int,
    ): AppPrivacyEntry {
        val lastUsed = app.lastUsedEpochMs?.coerceAtMost(nowEpochMs)
        val installed = app.firstInstallEpochMs.coerceAtMost(nowEpochMs)
        val reference = lastUsed ?: installed
        val unusedDays = ((nowEpochMs - reference) / MILLIS_PER_DAY).coerceAtLeast(0L)
        val reason = when {
            unusedDays < thresholdDays -> null
            lastUsed == null -> UnusedReason.NeverUsed
            else -> UnusedReason.LongUnused
        }
        return AppPrivacyEntry(
            packageName = packageName,
            label = sanitiseLabel(app.label, packageName),
            profile = app.profile,
            isSystemApp = app.isSystemApp,
            permissions = summarisePermissions(app.permissions),
            unusedDays = unusedDays,
            unusedReason = reason,
            sizeBytes = app.sizeBytes.coerceAtLeast(0L),
            isArchived = app.isArchived,
        )
    }

    private fun summarisePermissions(permissions: List<PermissionGrant>): PermissionSummary {
        // Duplicate rows for one permission collapse; a grant wins over a denial
        // only within the same row set the platform reported, so keep the last.
        val runtime = permissions.take(MAX_PERMISSIONS_PER_APP)
            .filter { it.isRuntime }
            .map { it.permissionName.trim() to it }
            .filter { (name, _) -> name.isNotEmpty() }
            .toMap()
        val grantedCategories = runtime.values
            .filter { it.granted }
            .map { it.category }
            .distinct()
            .sortedBy { it.ordinal }
        return PermissionSummary(
            requestedRuntimeCount = runtime.size,
            grantedRuntimeCount = runtime.values.count { it.granted },
            grantedSensitiveCategories = grantedCategories.filter { it.isSensitive },
            grantedCategories = grantedCategories,
        )
    }

    /**
     * Conservative on purpose. Never suggest archiving: system apps,
     * work/clone-profile apps (possibly admin-managed), already-archived
     * apps, default handlers, device admins, or apps with an enabled
     * accessibility service. Size alone never qualifies an app.
     */
    private fun isArchiveCandidate(app: AppPrivacyInput, entry: AppPrivacyEntry): Boolean =
        entry.isLongUnused &&
            !app.isSystemApp &&
            app.profile == ProfileKind.Personal &&
            !app.isArchived &&
            !app.isDefaultHandler &&
            !app.isDeviceAdmin &&
            !app.hasEnabledAccessibilityService

    private fun sanitiseLabel(raw: String?, packageName: String): String {
        val cleaned = raw
            ?.filterNot { it.isISOControl() || it in BIDI_OVERRIDES }
            ?.replace(WHITESPACE_RUN, " ")
            ?.trim()
            ?.take(MAX_LABEL_CHARS)
            ?.trim()
        return cleaned?.takeIf { it.isNotEmpty() } ?: packageName
    }

    private val WHITESPACE_RUN = Regex("\\s+")
    private val BIDI_OVERRIDES = setOf(
        '\u202A', '\u202B', '\u202C', '\u202D', '\u202E',
        '\u2066', '\u2067', '\u2068', '\u2069',
    )
}
