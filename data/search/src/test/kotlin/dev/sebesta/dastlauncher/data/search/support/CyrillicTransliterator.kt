package dev.sebesta.dastlauncher.data.search.support

import dev.sebesta.dastlauncher.data.search.normalize.LatinTransliterator
import dev.sebesta.dastlauncher.data.search.normalize.TextNormalizer

/** A transliterator for Cyrillic only, so that tests do not depend on the ICU data of the machine. */
object CyrillicTransliterator : LatinTransliterator {
    private val letters = mapOf(
        'а' to "a", 'б' to "b", 'в' to "v", 'г' to "g", 'д' to "d", 'е' to "e", 'ё' to "e", 'ж' to "z",
        'з' to "z", 'и' to "i", 'й' to "j", 'к' to "k", 'л' to "l", 'м' to "m", 'н' to "n", 'о' to "o",
        'п' to "p", 'р' to "r", 'с' to "s", 'т' to "t", 'у' to "u", 'ф' to "f", 'х' to "h", 'ц' to "c",
        'ч' to "č", 'ш' to "š", 'щ' to "šč", 'ъ' to "", 'ы' to "y", 'ь' to "", 'э' to "e", 'ю' to "u",
        'я' to "a",
    )

    override fun toLatin(text: String): String = buildString {
        for (c in text) {
            val mapped = letters[c.lowercaseChar()]
            when {
                mapped == null -> append(c)
                c.isUpperCase() -> append(mapped.replaceFirstChar { it.uppercase() })
                else -> append(mapped)
            }
        }
    }
}

val withTransliteration = TextNormalizer(CyrillicTransliterator)
val withoutTransliteration = TextNormalizer(null)
