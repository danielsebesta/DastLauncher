package dev.sebesta.dastlauncher.data.usage

import android.content.Intent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.Duration.Companion.days

@Singleton
internal class AndroidScreenTime @Inject constructor(
    private val reader: UsageStatsReader,
    private val resolveActivity: (Intent) -> Boolean,
    private val clock: () -> Long = System::currentTimeMillis,
) : ScreenTime {
    override fun hasUsageAccess(): Boolean = reader.hasAccess()

    override fun todayMinutes(packageName: String): Int? =
        reader.foregroundMillisToday(packageName)?.let { (it / MILLIS_PER_MINUTE).toInt() }

    override fun screenTimeScreen(packageName: String): Intent? = screenTimeIntent(packageName, resolveActivity)

    override fun usageAccessSettings(): Intent = usageAccessSettingsIntent()

    override suspend fun mostUsedPackages(limit: Int): List<String> = withContext(Dispatchers.IO) {
        reader.foregroundMillisSince(clock() - USED_WINDOW.inWholeMilliseconds)
            .filterValues { it >= MILLIS_PER_MINUTE }
            .entries
            .sortedByDescending { it.value }
            .take(limit)
            .map { it.key }
    }

    private companion object {
        const val MILLIS_PER_MINUTE = 60_000L
        val USED_WINDOW = 28.days
    }
}
