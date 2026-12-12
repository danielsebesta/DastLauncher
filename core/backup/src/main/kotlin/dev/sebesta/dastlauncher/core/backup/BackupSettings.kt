package dev.sebesta.dastlauncher.core.backup

data class BackupSettings(
    val flags: Map<String, Boolean> = emptyMap(),
    val numbers: Map<String, Int> = emptyMap(),
    val texts: Map<String, String> = emptyMap(),
    val choices: Map<String, String> = emptyMap(),
    val lists: Map<String, List<String>> = emptyMap(),
)
