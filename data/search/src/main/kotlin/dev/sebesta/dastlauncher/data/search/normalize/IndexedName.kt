package dev.sebesta.dastlauncher.data.search.normalize

class IndexedName internal constructor(val text: String, val forms: List<NameForm>) {
    val compact: String get() = forms.first().compact

    val isEmpty: Boolean get() = compact.isEmpty()
}
