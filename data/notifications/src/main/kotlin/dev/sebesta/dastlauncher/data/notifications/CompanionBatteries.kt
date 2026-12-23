package dev.sebesta.dastlauncher.data.notifications

import kotlinx.coroutines.flow.StateFlow

interface CompanionBatteries {
    val levels: StateFlow<List<CompanionBattery>>
}
