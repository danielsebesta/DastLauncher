package dev.sebesta.dastlauncher.data.search.provider

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.sebesta.dastlauncher.data.search.settings.LocaleKeyed
import java.text.Collator
import java.util.Locale
import javax.inject.Inject

internal class CurrentCollation(private val collator: () -> Collator) : Comparator<String> {
    @Inject
    constructor(@ApplicationContext context: Context) : this(
        LocaleKeyed(context) { Collator.getInstance(it.resources.configuration.locales[0]) }::get,
    )

    override fun compare(a: String, b: String): Int = collator().compare(a, b)

    companion object {
        fun of(locale: Locale): CurrentCollation {
            val collator = Collator.getInstance(locale)
            return CurrentCollation { collator }
        }
    }
}
