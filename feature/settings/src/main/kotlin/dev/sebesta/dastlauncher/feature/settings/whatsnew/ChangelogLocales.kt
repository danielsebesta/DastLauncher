package dev.sebesta.dastlauncher.feature.settings.whatsnew

import java.util.Locale

internal object ChangelogLocales {
    const val FALLBACK = "en-US"

    fun order(available: List<String>, wanted: List<Locale>): List<String> {
        val matches = wanted.takeWhile { it.language != ENGLISH }.flatMap { locale ->
            available.filter { it == locale.toLanguageTag() } +
                available.filter { languageOf(it) == languageOf(locale.language) }
        }
        return (matches + FALLBACK).distinct()
    }

    private fun languageOf(tag: String): String = Locale.forLanguageTag(tag).language

    private const val ENGLISH = "en"
}
