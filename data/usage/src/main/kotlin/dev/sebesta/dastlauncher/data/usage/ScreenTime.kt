package dev.sebesta.dastlauncher.data.usage

import android.content.Intent

interface ScreenTime {
    fun hasUsageAccess(): Boolean

    fun todayMinutes(packageName: String): Int?

    fun screenTimeScreen(packageName: String): Intent?

    fun usageAccessSettings(): Intent

    suspend fun mostUsedPackages(limit: Int): List<String> = emptyList()
}
