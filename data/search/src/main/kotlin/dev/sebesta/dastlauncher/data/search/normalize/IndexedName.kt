package dev.sebesta.dastlauncher.data.search.normalize

/** A name as indexed: as written and, for non-Latin text, transliterated. */
class IndexedName internal constructor(val text: String, val forms: List<NameForm>) {
    val compact: String get() = forms.first().compact

    val isEmpty: Boolean get() = compact.isEmpty()
}
