package dev.sebesta.dastlauncher.core.backup

data class ImportRequest(
    val ready: BackupReady,
    val device: DeviceSnapshot,
    val currentSettings: BackupSettings,
    val currentWebSearch: WebSearchChoice,
    val currentLayout: BackupLayout,
    val currentUsage: List<UsageRecord>,
    val selectedSections: Set<BackupSection> = BackupSection.entries.toSet(),
)
