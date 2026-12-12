package dev.sebesta.dastlauncher.data.icons

import android.graphics.Bitmap
import coil3.ImageLoader
import dev.sebesta.dastlauncher.core.common.IoDispatcher
import dev.sebesta.dastlauncher.core.model.AppEntryId
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class PlatformAppIconLoader @Inject constructor(
    private val pipeline: IconPipeline,
    @AppIconImages override val imageLoader: ImageLoader,
    @IoDispatcher private val dispatcher: CoroutineDispatcher,
) : AppIconLoader {
    override suspend fun kindOf(id: AppEntryId, style: IconStyle): AppIconKind? =
        withContext(dispatcher) { pipeline.kindOf(id, style) }

    override suspend fun profileBadge(profileSerial: Long): Bitmap? =
        withContext(dispatcher) { pipeline.profileBadge(profileSerial) }

    override fun invalidatePackage(packageName: String) {
        pipeline.forgetPackage(packageName)
        imageLoader.removeFromMemoryCache { it.isKeyOfPackage(packageName) }
    }

    override fun invalidateProfile(profileSerial: Long) {
        pipeline.forgetProfile(profileSerial)
        imageLoader.removeFromMemoryCache { it.isKeyOfProfile(profileSerial) }
    }
}
