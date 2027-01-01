package dev.sebesta.dastlauncher.feature.home

import android.content.Context
import android.content.Intent
import android.graphics.drawable.Drawable
import dev.sebesta.dastlauncher.core.common.DoNotDisturbSource
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.AppProfile
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.apps.LabelSections
import dev.sebesta.dastlauncher.data.apps.PrivateSpaceActions
import dev.sebesta.dastlauncher.data.apps.ResolvedShortcut
import dev.sebesta.dastlauncher.data.apps.ShortcutIconSource
import dev.sebesta.dastlauncher.data.apps.ShortcutResolver
import dev.sebesta.dastlauncher.data.apps.ShortcutStartResult
import dev.sebesta.dastlauncher.data.apps.SourceBounds
import dev.sebesta.dastlauncher.data.icons.InstalledIconPackCatalog
import dev.sebesta.dastlauncher.data.icons.InstalledIconPackOption
import dev.sebesta.dastlauncher.data.icons.choice.PerAppIconChoiceRepository
import dev.sebesta.dastlauncher.data.icons.resolve.PerAppIconChoice
import dev.sebesta.dastlauncher.data.library.ShortcutKey
import dev.sebesta.dastlauncher.data.media.HeadphoneConnection
import dev.sebesta.dastlauncher.data.media.MusicAppRepository
import dev.sebesta.dastlauncher.data.media.MusicAppSuggestion
import dev.sebesta.dastlauncher.data.usage.ResumedApps
import dev.sebesta.dastlauncher.data.usage.ScreenTime
import dev.sebesta.dastlauncher.data.usagebreaker.UsageBreakerPauseSettings
import dev.sebesta.dastlauncher.feature.home.dastbutton.DastButtonCapabilities
import dev.sebesta.dastlauncher.feature.home.dastbutton.DastButtonDevice
import dev.sebesta.dastlauncher.feature.home.dastbutton.TorchState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import java.text.Normalizer
import kotlin.time.Duration

internal object IdleMusicApps : MusicAppRepository {
    override val markedPackages: StateFlow<Set<String>> = MutableStateFlow(emptySet())
    override val connection: StateFlow<HeadphoneConnection?> = MutableStateFlow(null)
    override val suggestion: StateFlow<MusicAppSuggestion?> = MutableStateFlow(null)

    override suspend fun setMarked(entry: AppEntry, marked: Boolean) = Unit

    override fun dismissSuggestion() = Unit
}

internal object IdlePauseSettings : UsageBreakerPauseSettings {
    override val pauseLength: StateFlow<Duration> =
        MutableStateFlow(UsageBreakerPauseSettings.DEFAULT_PAUSE_LENGTH)

    override suspend fun setPauseLength(length: Duration) = Unit
}

internal object IdleScreenTime : ScreenTime {
    override fun hasUsageAccess(): Boolean = false

    override fun todayMinutes(packageName: String): Int? = null

    override fun screenTimeScreen(packageName: String): Intent? = null

    override fun usageAccessSettings(): Intent = Intent()
}

internal object IdleIconChoices : PerAppIconChoiceRepository {
    override val choices: Flow<Map<AppEntryId, PerAppIconChoice>> = flowOf(emptyMap())

    override suspend fun setChoice(id: AppEntryId, choice: PerAppIconChoice) = false

    override suspend fun clearChoice(id: AppEntryId) = Unit
}

internal object IdleIconPacks : InstalledIconPackCatalog {
    override val installedIconPacks = MutableStateFlow<List<InstalledIconPackOption>>(emptyList())

    override suspend fun refreshCatalog() = Unit

    override suspend fun previewIcon(packageName: String): Drawable? = null

    override suspend fun previewDrawableName(packageName: String): String? = null
}

internal object IdleShortcutResolver : ShortcutResolver {
    override val changes: Flow<String> = emptyFlow()

    override suspend fun resolve(
        keys: Collection<ShortcutKey>,
        profiles: List<AppProfile>,
    ): Map<ShortcutKey, ResolvedShortcut> = keys.associateWith { key ->
        ResolvedShortcut(
            key = key,
            label = key.packageName,
            ownerLabel = null,
            activityName = null,
            profileKind = ProfileKind.Personal,
            profileSerial = null,
            state = ResolvedShortcut.State.Unavailable,
        )
    }

    override suspend fun icon(
        key: ShortcutKey,
        profiles: List<AppProfile>,
        densityDpi: Int,
    ): ShortcutIconSource? = null

    override suspend fun start(
        key: ShortcutKey,
        profiles: List<AppProfile>,
        sourceBounds: SourceBounds?,
    ): ShortcutStartResult = ShortcutStartResult.Refused

    override fun invalidateAll() = Unit
}

internal object IdleLabelSections : LabelSections {
    override fun sectionOf(label: String): String {
        val firstLetter = label.firstOrNull()?.takeIf(Char::isLetter) ?: return "#"
        val decomposed = Normalizer.normalize(firstLetter.toString(), Normalizer.Form.NFD)
        return decomposed.firstOrNull(Char::isLetter)?.uppercaseChar()?.toString() ?: "#"
    }

    override fun compare(first: String, second: String): Int {
        val bySection = sectionOrder(sectionOf(first)).compareTo(sectionOrder(sectionOf(second)))
        return if (bySection != 0) bySection else first.compareTo(second, ignoreCase = true)
    }

    private fun sectionOrder(section: String): Int = if (section == "#") Int.MAX_VALUE else section.first().code
}

internal object IdleUndoAccessibility : UndoAccessibility {
    override fun plan(): UndoSnackbarPlan =
        UndoSnackbarPolicy.plan(accessibilityEnabled = false, touchExplorationEnabled = false)
}

internal object IdleDastButtonDevice : DastButtonDevice {
    override val torch: Flow<TorchState> = flowOf(TorchState())

    override fun setTorch(on: Boolean): Boolean = false

    override fun capabilities(): DastButtonCapabilities = DastButtonCapabilities()
}

internal object IdlePrivateSpaceActions : PrivateSpaceActions {
    override val offersSettings: Boolean = false

    override fun installApps(host: Context, profileSerial: Long): Boolean = false

    override fun openSettings(host: Context): Boolean = false
}

internal object DoNotDisturbOff : DoNotDisturbSource {
    override val doNotDisturbOn: Flow<Boolean> = flowOf(false)
}

internal val NoResumedApps = ResumedApps { _, _ -> null }
