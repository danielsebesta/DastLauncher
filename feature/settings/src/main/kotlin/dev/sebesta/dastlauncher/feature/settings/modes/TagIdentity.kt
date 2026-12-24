package dev.sebesta.dastlauncher.feature.settings.modes

internal object TagIdentity {
    private const val SHORT_ID_LENGTH = 8
    private const val RANDOM_ID_PREFIX = "08"

    fun changesEveryTime(tagId: String): Boolean =
        tagId.length == SHORT_ID_LENGTH && tagId.startsWith(RANDOM_ID_PREFIX)
}
