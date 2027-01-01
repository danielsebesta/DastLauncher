package dev.sebesta.dastlauncher.data.search.normalize

class NameForm internal constructor(
    val compact: String,
    private val wordStarts: IntArray,
    private val initials: Array<Array<String>>,
) {
    val wordCount: Int get() = wordStarts.size

    internal fun wordStartAt(word: Int): Int = wordStarts[word]

    internal fun initialsAt(word: Int): Array<String> = initials[word]

    internal fun wordIndexAt(compactIndex: Int): Int {
        var word = 0
        while (word + 1 < wordStarts.size && wordStarts[word + 1] <= compactIndex) word++
        return word
    }
}
