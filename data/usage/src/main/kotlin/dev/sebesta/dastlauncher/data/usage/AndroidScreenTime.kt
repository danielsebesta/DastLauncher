package dev.sebesta.dastlauncher.data.usage

import android.content.Intent
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class AndroidScreenTime @Inject constructor(
    private val reader: UsageStatsReader,
    private val resolveActivity: (Intent) -> Boolean,
) : ScreenTime {
    override fun hasUsageAccess(): Boolean = reader.hasAccess()

    override fun todayMinutes(packageName: String): Int? =
        reader.foregroundMillisToday(packageName)?.let { (it / MILLIS_PER_MINUTE).toInt() }

    override fun screenTimeScreen(packageName: String): Intent? = screenTimeIntent(packageName, resolveActivity)

    override fun usageAccessSettings(): Intent = usageAccessSettingsIntent()

    private companion object {
        const val MILLIS_PER_MINUTE = 60_000L
    }
}
