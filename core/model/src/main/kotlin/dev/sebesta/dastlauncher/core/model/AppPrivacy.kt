package dev.sebesta.dastlauncher.core.model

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

data class PermissionGrant(
    val permissionName: String,
    val granted: Boolean,
    val isRuntime: Boolean,
) {
    val category: PermissionCategory
        get() = PermissionCategory.fromPermissionName(permissionName)
}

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

data class PermissionSummary(
    val requestedRuntimeCount: Int,
    val grantedRuntimeCount: Int,
    val grantedSensitiveCategories: List<PermissionCategory>,
    val grantedCategories: List<PermissionCategory>,
)

enum class UnusedReason {
    LongUnused,

    NeverUsed,
}

data class AppPrivacyEntry(
    val packageName: String,
    val label: String,
    val profile: ProfileKind,
    val isSystemApp: Boolean,
    val permissions: PermissionSummary,
    val unusedDays: Long,
    val unusedReason: UnusedReason?,
    val sizeBytes: Long,
    val isArchived: Boolean,
) {
    val isLongUnused: Boolean
        get() = unusedReason != null
}

data class ArchiveCandidate(
    val entry: AppPrivacyEntry,
    val reasons: List<UnusedReason>,
    val isLarge: Boolean,
) {
    val requiresUserConfirmation: Boolean = true
}

enum class AppSettingsDestination {
    AppDetails,

    UsageAccess,
}

data class AppPrivacyOverview(
    val unusedThresholdDays: Int,
    val sections: List<ProfilePrivacySection>,
    val archiveCandidates: List<ArchiveCandidate>,
    val totalAppCount: Int,
    val appsWithSensitiveGrants: Int,
    val longUnusedCount: Int,
    val candidateSizeBytes: Long,
) {
    val isEmpty: Boolean
        get() = totalAppCount == 0
}

data class ProfilePrivacySection(
    val kind: ProfileKind,
    val entries: List<AppPrivacyEntry>,
)

object AppPrivacyAnalyzer {
    const val DEFAULT_UNUSED_THRESHOLD_DAYS: Int = 90
    const val MIN_UNUSED_THRESHOLD_DAYS: Int = 30
    const val MAX_UNUSED_THRESHOLD_DAYS: Int = 365

    const val LARGE_APP_BYTES: Long = 200L * 1024L * 1024L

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
