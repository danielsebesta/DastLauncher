package dev.sebesta.dastlauncher.data.apps

import android.graphics.Bitmap
import coil3.ImageLoader
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.icons.AppIconKind
import dev.sebesta.dastlauncher.data.icons.AppIconLoader
import dev.sebesta.dastlauncher.data.icons.IconStyle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** The icon loader as the app index uses it: it draws nothing, and it records what it is told to forget and to keep. */
internal class RecordingAppIconLoader : AppIconLoader {
    override val imageLoader: ImageLoader get() = error("The index never draws an icon")

    override val revision: StateFlow<Int> = MutableStateFlow(0)

    private val privateProfile = MutableStateFlow<Long?>(null)

    override val privateProfileSerial: StateFlow<Long?> = privateProfile.asStateFlow()
    override val themedIcons: StateFlow<Boolean> = MutableStateFlow(false)

    val forgottenProfiles = mutableListOf<Long>()

    override suspend fun kindOf(id: AppEntryId, style: IconStyle): AppIconKind? = null

    override suspend fun profileBadge(profileSerial: Long): Bitmap? = null

    override fun invalidatePackage(packageName: String) = Unit

    override fun invalidateProfile(profileSerial: Long) {
        forgottenProfiles += profileSerial
    }

    override fun setPrivateProfileSerial(serial: Long?) {
        privateProfile.value = serial
    }
}
