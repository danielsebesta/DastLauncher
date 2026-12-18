package dev.sebesta.dastlauncher.data.search

import dev.sebesta.dastlauncher.data.search.match.GlobPattern
import dev.sebesta.dastlauncher.data.search.normalize.IndexedName
import dev.sebesta.dastlauncher.data.search.normalize.TextNormalizer
import dev.sebesta.dastlauncher.data.usage.UsageSnapshot
import dev.sebesta.dastlauncher.data.usage.UsageStore
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** The text in the field, normalised once for all providers. */
class SearchQuery(val text: String, normalizer: TextNormalizer) {
    internal val name: IndexedName = normalizer.index(text)

    /** The glob the user typed, when the text is one; entry matching then anchors on it instead of the tiers. */
    internal val glob: GlobPattern? = GlobPattern.parse(text, normalizer)

    private val snapshotMutex = Mutex()
    private var snapshot: UsageSnapshot? = null

    /**
     * The usage snapshot for this keystroke, taken once and shared: apps, shortcuts, settings and contacts used
     * to decode and decay the whole usage store four times per character typed.
     */
    internal suspend fun usageSnapshot(store: UsageStore): UsageSnapshot = snapshotMutex.withLock {
        snapshot ?: store.snapshot().also { snapshot = it }
    }

    val compactLength: Int get() = name.compact.length

    /** Whether any name could match: text without a letter or digit matches nothing (rule 15). */
    val isMatchable: Boolean get() = !name.isEmpty

    /** Rule 9. The tools, typed values and web search read the whole text; the others read its compact form. */
    fun isLongEnoughFor(source: SearchSource): Boolean = when (source) {
        SearchSource.Tools, SearchSource.TypedValues, SearchSource.Web -> text.isNotBlank()
        SearchSource.Commands -> text.trimStart().startsWith("/")
        else -> compactLength >= source.minTextLength
    }
}
