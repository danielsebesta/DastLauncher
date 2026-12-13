package dev.sebesta.dastlauncher.data.notifications.inbox

/** Fifteen minutes: a paused player stays up, then the card collapses. */
internal const val PAUSED_PLAYER_WINDOW_MILLIS = 900_000L

internal fun projectMedia(
    records: List<MediaRecord>,
    settings: MediaSettings,
    nowMillis: Long,
): MediaSnapshot {
    val active = records.filter { it.isShown(settings, nowMillis) }
    val card = active
        .filter { !it.hidden }
        .minWithOrNull(compareBy({ it.rank() }, { it.playback.listOrder }, { it.id }))
        ?.toCard(settings.showAlbumArtwork)
    val ids = active.sortedWith(compareBy({ it.playback.listOrder }, { it.id })).map { it.id }
    return MediaSnapshot(card = card, activeSessionIds = ids)
}

private fun MediaRecord.isShown(settings: MediaSettings, nowMillis: Long): Boolean = when (playback.phase) {
    PlaybackPhase.PLAYING, PlaybackPhase.BUFFERING -> true
    PlaybackPhase.PAUSED -> settings.keepPausedPlayerBriefly && pausedWithinWindow(nowMillis)
    PlaybackPhase.STOPPED, PlaybackPhase.NONE, PlaybackPhase.ERROR -> false
}

private fun MediaRecord.pausedWithinWindow(nowMillis: Long): Boolean {
    val pausedAt = playback.pausedAtMillis ?: return false
    return nowMillis - pausedAt < PAUSED_PLAYER_WINDOW_MILLIS
}

private fun MediaRecord.rank(): Int = when (playback.phase) {
    PlaybackPhase.PLAYING, PlaybackPhase.BUFFERING -> 0
    PlaybackPhase.PAUSED -> 1
    PlaybackPhase.STOPPED, PlaybackPhase.NONE, PlaybackPhase.ERROR -> 2
}

private fun MediaRecord.toCard(showArtwork: Boolean): MediaCard {
    val shown = if (showArtwork) track.artwork else ResolvedArtwork(contentUri = null, inline = false)
    return MediaCard(
        sessionId = id,
        packageName = packageName,
        profile = profile,
        phase = playback.phase,
        title = track.title,
        artist = track.artist,
        artwork = MediaArtwork(contentUri = shown.contentUri, inline = shown.inline),
    )
}
