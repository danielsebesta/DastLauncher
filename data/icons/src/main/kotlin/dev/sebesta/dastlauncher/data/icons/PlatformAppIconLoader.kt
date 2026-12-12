package dev.sebesta.dastlauncher.data.icons

import android.graphics.Bitmap
import coil3.ImageLoader
import dev.sebesta.dastlauncher.core.common.IoDispatcher
import dev.sebesta.dastlauncher.core.model.AppEntryId
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class PlatformAppIconLoader @Inject constructor(
    private val pipeline: IconPipeline,
    @AppIconImages override val imageLoader: ImageLoader,
    @IoDispatcher private val dispatcher: CoroutineDispatcher,
) : AppIconLoader {
    private val forgotten = MutableStateFlow(0)
    private val privateProfile = MutableStateFlow<Long?>(null)

    override val revision: StateFlow<Int> = forgotten.asStateFlow()

    override val privateProfileSerial: StateFlow<Long?> = privateProfile.asStateFlow()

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
        forgotten.update { it + 1 }
    }

    override fun invalidateProfile(profileSerial: Long) {
        pipeline.forgetProfile(profileSerial)
        imageLoader.removeFromMemoryCache { it.isKeyOfProfile(profileSerial) }
        forgotten.update { it + 1 }
    }
}
