package dev.sebesta.dastlauncher.feature.home

import android.content.Intent
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.media.HeadphoneConnection
import dev.sebesta.dastlauncher.data.media.MusicAppRepository
import dev.sebesta.dastlauncher.data.media.MusicAppSuggestion
import dev.sebesta.dastlauncher.data.usage.ScreenTime
import dev.sebesta.dastlauncher.data.usagebreaker.UsageBreakerPauseSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlin.time.Duration

/** No music apps marked and no suggestion, for hosts and tests that do not wire `data/media`. */
internal object IdleMusicApps : MusicAppRepository {
    override val markedPackages: StateFlow<Set<String>> = MutableStateFlow(emptySet())
    override val connection: StateFlow<HeadphoneConnection?> = MutableStateFlow(null)
    override val suggestion: StateFlow<MusicAppSuggestion?> = MutableStateFlow(null)

    override suspend fun setMarked(entry: AppEntry, marked: Boolean) = Unit

    override suspend fun toggleMarked(entry: AppEntry): Boolean = false

    override fun isMarked(id: AppEntryId): Boolean = false

    override fun dismissSuggestion() = Unit
}

/** The default pause length, for hosts and tests that do not wire `data/usagebreaker` settings. */
internal object IdlePauseSettings : UsageBreakerPauseSettings {
    override val pauseLength: StateFlow<Duration> =
        MutableStateFlow(UsageBreakerPauseSettings.DEFAULT_PAUSE_LENGTH)

    override suspend fun setPauseLength(length: Duration) = Unit
}

/** No screen-time screen and no usage access, for hosts and tests that do not wire `data/usage`. */
internal object IdleScreenTime : ScreenTime {
    override fun hasUsageAccess(): Boolean = false

    override fun todayMinutes(packageName: String): Int? = null

    override fun screenTimeScreen(packageName: String): Intent? = null

    override fun usageAccessSettings(): Intent = Intent()
}
