package dev.sebesta.dastlauncher.data.search.normalize

fun interface LatinTransliterator {
    fun toLatin(text: String): String
}
