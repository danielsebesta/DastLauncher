package dev.sebesta.dastlauncher.data.media

data class MusicAppSuggestion(
    val packageName: String,
    val appLabel: String,
    val connection: HeadphoneConnection,
) {
    override fun toString(): String =
        "MusicAppSuggestion(connectionId=${connection.id}, kind=${connection.kind}, labelLength=${appLabel.length})"
}
