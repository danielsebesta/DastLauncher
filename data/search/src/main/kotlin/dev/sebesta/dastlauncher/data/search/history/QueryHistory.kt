package dev.sebesta.dastlauncher.data.search.history

import dev.sebesta.dastlauncher.data.search.normalize.TextNormalizer
import kotlin.math.pow

/**
 * How query history behaves. Off by default: the search spec says the typed text is never stored, so this is
 * an opt-in the user turns on knowingly, on this device only, and turning it off erases what was kept.
 */
data class QueryHistoryConfig(
    val enabled: Boolean = false,
    val maxEntries: Int = 50,
    val retentionDays: Int = 90,
)

/** One remembered query: as last typed, how often it led somewhere, and when it last did. */
data class QueryHistoryEntry(val text: String, val count: Int, val lastUsedMillis: Long)

/**
 * Recent and frequent queries as a pure immutable value. The caller records a query only when it opened a
 * result — never per keystroke — and this type enforces the rest: nothing is kept while disabled, slash
 * commands, e-mail addresses and phone-number-shaped text are refused even when enabled, entries expire after
 * [QueryHistoryConfig.retentionDays], and the book is capped.
 *
 * Suggestions rank by a decayed frequency (half-life [HALF_LIFE_DAYS] days) so a query used often last month
 * still beats one used once yesterday, but not forever. Ties break by recency, then text, so the order is
 * the same on every run for the same inputs.
 */
class QueryHistory private constructor(
    val config: QueryHistoryConfig,
    val entries: List<QueryHistoryEntry>,
) {
    /** The history with [text] counted once more at [nowMillis]; unchanged while disabled or refused. */
    fun record(text: String, nowMillis: Long): QueryHistory {
        if (!config.enabled) return this
        val cleaned = cleaned(text) ?: return prune(nowMillis)
        val key = folded(cleaned)
        val existing = entries.firstOrNull { folded(it.text) == key }
        val updated = if (existing == null) {
            entries + QueryHistoryEntry(cleaned, count = 1, lastUsedMillis = nowMillis)
        } else {
            entries.map {
                if (it === existing) {
                    it.copy(text = cleaned, count = it.count + 1, lastUsedMillis = maxOf(it.lastUsedMillis, nowMillis))
                } else {
                    it
                }
            }
        }
        return QueryHistory(config, updated).prune(nowMillis).capped(nowMillis, keep = key)
    }

    /**
     * Entries whose folded text starts with the folded [prefix] (empty prefix: all), best first.
     * Empty while disabled, so a caller can ask unconditionally.
     */
    fun suggestions(prefix: String, nowMillis: Long, limit: Int = 5): List<QueryHistoryEntry> {
        if (!config.enabled || limit <= 0) return emptyList()
        val key = folded(prefix)
        return prune(nowMillis).entries
            .filter { folded(it.text).startsWith(key) }
            .sortedWith(
                compareByDescending<QueryHistoryEntry> { score(it, nowMillis) }
                    .thenByDescending { it.lastUsedMillis }
                    .thenBy { it.text },
            )
            .take(limit)
    }

    /** The most recently used entries, newest first. */
    fun recent(nowMillis: Long, limit: Int = 5): List<QueryHistoryEntry> {
        if (!config.enabled || limit <= 0) return emptyList()
        return prune(nowMillis).entries
            .sortedWith(compareByDescending<QueryHistoryEntry> { it.lastUsedMillis }.thenBy { it.text })
            .take(limit)
    }

    /** The history without [text] (folded comparison): one row's delete action. */
    fun delete(text: String): QueryHistory {
        val key = folded(text)
        return QueryHistory(config, entries.filterNot { folded(it.text) == key })
    }

    /** The history with every entry gone, keeping the on/off choice: the settings "clear" action. */
    fun clear(): QueryHistory = QueryHistory(config, emptyList())

    /**
     * The history under [newConfig]. Switching off erases the entries in the same step, so there is no state
     * where history is off but the old queries still sit on disk waiting to be switched back on.
     */
    fun withConfig(newConfig: QueryHistoryConfig): QueryHistory =
        if (newConfig.enabled) QueryHistory(newConfig, entries) else QueryHistory(newConfig, emptyList())

    /** One line per entry: count, last use, escaped text. The config is stored separately by the caller. */
    fun encode(): String = entries.joinToString("\n") { entry ->
        "${entry.count}\t${entry.lastUsedMillis}\t${escape(entry.text)}"
    }

    private fun prune(nowMillis: Long): QueryHistory {
        val oldest = nowMillis - config.retentionDays.coerceAtLeast(1) * DAY_MILLIS
        return QueryHistory(config, entries.filter { it.lastUsedMillis >= oldest })
    }

    /** Drops the weakest entries over the cap, never the one just recorded ([keep]). */
    private fun capped(nowMillis: Long, keep: String): QueryHistory {
        val cap = config.maxEntries.coerceAtLeast(1)
        if (entries.size <= cap) return this
        val weakestFirst = entries
            .filterNot { folded(it.text) == keep }
            .sortedWith(compareBy<QueryHistoryEntry> { score(it, nowMillis) }.thenBy { it.lastUsedMillis })
        val dropped = weakestFirst.take(entries.size - cap).toSet()
        return QueryHistory(config, entries.filterNot { it in dropped })
    }

    private fun score(entry: QueryHistoryEntry, nowMillis: Long): Double {
        val ageDays = ((nowMillis - entry.lastUsedMillis).coerceAtLeast(0) / DAY_MILLIS).toDouble()
        return entry.count * 0.5.pow(ageDays / HALF_LIFE_DAYS)
    }

    companion object {
        const val MAX_TEXT_LENGTH = 80
        private const val DAY_MILLIS = 24L * 60 * 60 * 1000
        private const val HALF_LIFE_DAYS = 30.0

        fun empty(config: QueryHistoryConfig = QueryHistoryConfig()): QueryHistory =
            QueryHistory(config, emptyList())

        /** Reads [encode] output under [config]; damaged lines are skipped, and a disabled config reads empty. */
        fun decode(encoded: String, config: QueryHistoryConfig): QueryHistory {
            if (!config.enabled) return empty(config)
            val entries = encoded.lineSequence().mapNotNull { line ->
                val parts = line.split("\t", limit = 3)
                if (parts.size != 3) return@mapNotNull null
                val count = parts[0].toIntOrNull()?.takeIf { it > 0 } ?: return@mapNotNull null
                val last = parts[1].toLongOrNull() ?: return@mapNotNull null
                val text = cleaned(unescape(parts[2])) ?: return@mapNotNull null
                QueryHistoryEntry(text, count, last)
            }.toList()
            // A hand-edited or damaged store must not resurrect duplicates the recorder would never write.
            val deduped = entries.groupBy { folded(it.text) }.values.map { group ->
                group.maxBy { it.lastUsedMillis }.copy(count = group.sumOf { it.count })
            }
            return QueryHistory(config, deduped)
        }

        /**
         * The text worth remembering, or null. Besides blank/overlong/control text this refuses what is
         * private by shape rather than by topic: a slash command, anything with `@`, and phone-number-shaped
         * text (digits and phone punctuation only, at least seven digits).
         */
        fun cleaned(text: String): String? {
            val value = text.trim().replace(whitespace, " ")
            if (value.length < 2 || value.length > MAX_TEXT_LENGTH) return null
            if (value.startsWith("/") || '@' in value || value.any { it.isISOControl() }) return null
            val phoneShaped = value.all { it.isDigit() || it in "+()-. " } && value.count { it.isDigit() } >= 7
            return value.takeUnless { phoneShaped }
        }

        private val normalizer = TextNormalizer()
        private val whitespace = Regex("""\s+""")

        private fun folded(text: String): String = normalizer.foldText(text).trim().replace(whitespace, " ")

        private fun escape(text: String): String =
            text.replace("\\", "\\\\").replace("\t", "\\t").replace("\n", "\\n")

        private fun unescape(text: String): String {
            val result = StringBuilder(text.length)
            var i = 0
            while (i < text.length) {
                if (text[i] == '\\' && i + 1 < text.length) {
                    when (text[i + 1]) {
                        't' -> result.append('\t')
                        'n' -> result.append('\n')
                        '\\' -> result.append('\\')
                        else -> result.append(text[i + 1])
                    }
                    i += 2
                } else {
                    result.append(text[i])
                    i++
                }
            }
            return result.toString()
        }
    }
}
