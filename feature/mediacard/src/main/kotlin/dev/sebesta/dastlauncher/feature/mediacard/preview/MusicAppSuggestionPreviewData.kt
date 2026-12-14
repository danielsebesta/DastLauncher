package dev.sebesta.dastlauncher.feature.mediacard.preview

import dev.sebesta.dastlauncher.data.media.HeadphoneConnection
import dev.sebesta.dastlauncher.data.media.HeadphoneKind
import dev.sebesta.dastlauncher.data.media.MusicAppSuggestion

internal object MusicAppSuggestionPreviewData {
    val wired =
        MusicAppSuggestion(
            packageName = "com.example.music",
            appLabel = "Music",
            connection = HeadphoneConnection(id = 1, kind = HeadphoneKind.Wired),
        )

    val bluetooth =
        MusicAppSuggestion(
            packageName = "com.example.player",
            appLabel = "Player",
            connection = HeadphoneConnection(id = 2, kind = HeadphoneKind.Bluetooth),
        )
}
