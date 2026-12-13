package dev.sebesta.dastlauncher.data.icons

import android.graphics.Bitmap
import coil3.ImageLoader
import dev.sebesta.dastlauncher.core.common.IoDispatcher
import dev.sebesta.dastlauncher.core.datastore.LauncherSettingsStore
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.settings.SettingsRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class PlatformAppIconLoader @Inject constructor(
    private val pipeline: IconPipeline,
    @AppIconImages override val imageLoader: ImageLoader,
    @IoDispatcher private val dispatcher: CoroutineDispatcher,
    private val packSource: IconPackSource,
    private val settingsStore: LauncherSettingsStore,
    settingsRepository: SettingsRepository,
    @IconsScope scope: CoroutineScope,
) : AppIconLoader {
    private val forgotten = MutableStateFlow(0)
    private val privateProfile = MutableStateFlow<Long?>(null)
    private val themed = MutableStateFlow(false)

    override val revision: StateFlow<Int> = forgotten.asStateFlow()

    override val privateProfileSerial: StateFlow<Long?> = privateProfile.asStateFlow()

    override val themedIcons: StateFlow<Boolean> = themed.asStateFlow()

    init {
        // The packs in use come from the settings store; a finished refresh forgets every finished icon, because
        // any of them may have been drawn from the pack that just changed.
        scope.launch { settingsStore.iconPacks.collect { packs -> packSource.setActivePacks(packs) } }
        // The themed switch likewise: shown icons follow it, and the style is part of their cache keys, so a
        // switch needs no forgetting - the other style is simply another entry.
        scope.launch { settingsRepository.appearance.collect { appearance -> themed.value = appearance.themedIcons } }
        scope.launch {
            packSource.revision.collect { finished ->
                if (finished == 0) return@collect
                pipeline.forgetAllKinds()
                imageLoader.memoryCache?.clear()
                forgotten.update { value -> value + 1 }
            }
        }
    }

    override fun setPrivateProfileSerial(serial: Long?) {
        privateProfile.value = serial
    }

    override suspend fun kindOf(id: AppEntryId, style: IconStyle): AppIconKind? =
        withContext(dispatcher) { pipeline.kindOf(id, style) }

    override suspend fun profileBadge(profileSerial: Long): Bitmap? =
        withContext(dispatcher) { pipeline.profileBadge(profileSerial) }

    override fun invalidatePackage(packageName: String) {
        pipeline.forgetPackage(packageName)
        imageLoader.removeFromMemoryCache { it.isKeyOfPackage(packageName) }
        packSource.invalidate(packageName)
        forgotten.update { it + 1 }
    }

    override fun invalidateProfile(profileSerial: Long) {
        pipeline.forgetProfile(profileSerial)
        imageLoader.removeFromMemoryCache { it.isKeyOfProfile(profileSerial) }
        forgotten.update { it + 1 }
    }
}
