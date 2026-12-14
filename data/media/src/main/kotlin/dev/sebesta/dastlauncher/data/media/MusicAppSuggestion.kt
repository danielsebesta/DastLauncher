package dev.sebesta.dastlauncher.data.media

/**
 * A marked music app offered because headphones just connected (parity row M3). Shown at most once per
 * [connection]; the label comes from the app index, so nothing here is persisted.
 */
data class MusicAppSuggestion(
    val packageName: String,
    val appLabel: String,
    val connection: HeadphoneConnection,
) {
    override fun toString(): String =
        "MusicAppSuggestion(connectionId=${connection.id}, kind=${connection.kind}, labelLength=${appLabel.length})"
}
