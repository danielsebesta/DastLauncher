package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import android.content.Intent
import dev.sebesta.dastlauncher.data.usage.ScreenTime

internal class FakeScreenTime(private val mostUsed: List<String> = emptyList()) : ScreenTime {
    override fun hasUsageAccess(): Boolean = mostUsed.isNotEmpty()

    override fun todayMinutes(packageName: String): Int? = null

    override fun screenTimeScreen(packageName: String): Intent? = null

    override fun usageAccessSettings(): Intent = Intent()

    override suspend fun mostUsedPackages(limit: Int): List<String> = mostUsed.take(limit)
}
