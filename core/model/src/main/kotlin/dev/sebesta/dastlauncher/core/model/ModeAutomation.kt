package dev.sebesta.dastlauncher.core.model

enum class ModeAutomation {
    None,
    Schedule,
    DoNotDisturb,
}

fun List<LauncherMode>.automation(): ModeAutomation = when {
    any { it.schedule != null } -> ModeAutomation.Schedule
    any { it.followsDoNotDisturb } -> ModeAutomation.DoNotDisturb
    else -> ModeAutomation.None
}

fun selectedManualModeId(modes: List<LauncherMode>, manualModeId: String?): String? =
    manualModeId?.takeIf { id -> id == LauncherModes.NO_MODE || modes.any { it.id == id } }
