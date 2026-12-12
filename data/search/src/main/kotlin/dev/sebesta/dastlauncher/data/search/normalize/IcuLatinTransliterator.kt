package dev.sebesta.dastlauncher.data.search.normalize

import android.icu.text.Transliterator

/** Transliteration through the platform's ICU (API 29). */
internal class IcuLatinTransliterator private constructor(private val transliterator: Transliterator) :
    LatinTransliterator {
    override fun toLatin(text: String): String = transliterator.transliterate(text)

    companion object {
        private const val ID = "Any-Latin"

        /** The reference does not promise which transliterator IDs a device ships, so absence is not an error. */
        fun createOrNull(): LatinTransliterator? = try {
            IcuLatinTransliterator(Transliterator.getInstance(ID))
        } catch (_: IllegalArgumentException) {
            null
        }
    }
}
