package dev.sebesta.dastlauncher.data.search.normalize

/** Turns text in any script into Latin letters. Quality is best effort for Chinese, Japanese and Korean. */
fun interface LatinTransliterator {
    fun toLatin(text: String): String
}
