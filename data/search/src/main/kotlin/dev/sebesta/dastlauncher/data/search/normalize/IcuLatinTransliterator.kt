package dev.sebesta.dastlauncher.data.search.normalize

import android.icu.text.Transliterator

internal class IcuLatinTransliterator private constructor(private val transliterator: Transliterator) :
    LatinTransliterator {
    override fun toLatin(text: String): String = transliterator.transliterate(text)

    companion object {
        private const val ID = "Any-Latin"

        fun createOrNull(): LatinTransliterator? = try {
            IcuLatinTransliterator(Transliterator.getInstance(ID))
        } catch (_: IllegalArgumentException) {
            null
        }
    }
}
