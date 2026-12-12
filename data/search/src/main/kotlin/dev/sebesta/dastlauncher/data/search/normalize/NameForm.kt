package dev.sebesta.dastlauncher.data.search.normalize

/**
 * One normalised reading of a name: its compact form, where the words start in it, and the initials each word offers.
 *
 * The source offsets map each compact character back to the text it came from, so matches can be highlighted. They
 * are absent for a transliterated reading, which has no counterpart in the text as written.
 */
class NameForm internal constructor(
    val compact: String,
    private val wordStarts: IntArray,
    private val initials: Array<Array<String>>,
    private val sourceStarts: IntArray,
    private val sourceEnds: IntArray,
) {
    val wordCount: Int get() = wordStarts.size

    internal val hasSourceOffsets: Boolean get() = sourceStarts.isNotEmpty()

    internal fun wordStartAt(word: Int): Int = wordStarts[word]

    internal fun initialsAt(word: Int): Array<String> = initials[word]

    internal fun sourceStartAt(compactIndex: Int): Int = sourceStarts[compactIndex]

    internal fun sourceEndAt(compactIndex: Int): Int = sourceEnds[compactIndex]

    internal fun wordIndexAt(compactIndex: Int): Int {
        var word = 0
        while (word + 1 < wordStarts.size && wordStarts[word + 1] <= compactIndex) word++
        return word
    }
}
