package dev.sebesta.dastlauncher.feature.search

import androidx.compose.runtime.Immutable

/**
 * The web hand-off waiting for a yes. [text] and [url] are what would leave the device, so [toString] leaves them out
 * (rule 66).
 */
@Immutable
internal data class WebPrivacyPrompt(
    val engineId: String,
    val text: String,
    val url: String?,
) {
    override fun toString(): String = "WebPrivacyPrompt(engineId=$engineId)"
}
