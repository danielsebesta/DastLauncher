package dev.sebesta.dastlauncher.data.search

import dev.sebesta.dastlauncher.data.search.match.GlobPattern
import dev.sebesta.dastlauncher.data.search.normalize.IndexedName
import dev.sebesta.dastlauncher.data.search.normalize.TextNormalizer
import dev.sebesta.dastlauncher.data.usage.UsageSnapshot
import dev.sebesta.dastlauncher.data.usage.UsageStore
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class SearchQuery(val text: String, normalizer: TextNormalizer) {
    internal val name: IndexedName = normalizer.index(text)

    internal val glob: GlobPattern? = GlobPattern.parse(text, normalizer)

    private val snapshotMutex = Mutex()
    private var snapshot: UsageSnapshot? = null

    internal suspend fun usageSnapshot(store: UsageStore): UsageSnapshot = snapshotMutex.withLock {
        snapshot ?: store.snapshot().also { snapshot = it }
    }

    val compactLength: Int get() = name.compact.length

    val isMatchable: Boolean get() = !name.isEmpty

    fun isLongEnoughFor(source: SearchSource): Boolean = when (source) {
        SearchSource.Tools, SearchSource.TypedValues, SearchSource.Web -> text.isNotBlank()
        SearchSource.Commands -> text.trimStart().startsWith("/")
        else -> compactLength >= source.minTextLength
    }
}
