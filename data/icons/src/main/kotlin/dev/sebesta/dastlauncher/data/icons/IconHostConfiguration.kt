package dev.sebesta.dastlauncher.data.icons

import android.content.Context
import android.content.res.Configuration
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/** The launcher configuration icon packs must follow when loading night drawables. */
@Singleton
internal class IconHostConfiguration @Inject constructor(
    @ApplicationContext context: Context,
) {
    private val host = MutableStateFlow(Configuration(context.resources.configuration))
    val configuration: StateFlow<Configuration> = host.asStateFlow()

    fun update(configuration: Configuration) {
        val next = Configuration(configuration)
        if (host.value.differsForIcons(next)) {
            host.value = next
        }
    }

    private fun Configuration.differsForIcons(other: Configuration): Boolean =
        uiMode and Configuration.UI_MODE_NIGHT_MASK != other.uiMode and Configuration.UI_MODE_NIGHT_MASK ||
            densityDpi != other.densityDpi ||
            fontScale != other.fontScale
}
