package dev.sebesta.dastlauncher.data.usage

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.IOException
import java.util.Base64

private const val RECORD_PREFIX = "usage_"
private const val VALUE_SEPARATOR = "|"
private const val VALUE_PART_COUNT = 2
private const val KEY_PART_COUNT = 3
private const val BASE64_QUANTUM = 4

internal class DataStoreUsageStore(
    private val store: DataStore<Preferences>,
    private val clock: () -> Long = System::currentTimeMillis,
    private val speed: () -> RankingSpeed = { RankingSpeed.Normal },
) : UsageStore {
    private val mutex = Mutex()
    private var decoded: Pair<Preferences, Map<UsageKey, UsageRecord>>? = null

    private val preferences = store.data.catch { cause ->
        if (cause is IOException) emit(emptyPreferences()) else throw cause
    }

    override suspend fun snapshot(): UsageSnapshot = mutex.withLock {
        val halfLife = speed().halfLifeDays
        if (halfLife == null) {
            clearPersisted()
            UsageSnapshot.Empty
        } else {
            val now = clock()
            UsageSnapshot(
                recordsOf(preferences.first()).mapValues { (_, record) ->
                    record.copy(score = UsageDecay.decayed(record, now, halfLife))
                },
            )
        }
    }

    private fun recordsOf(current: Preferences): Map<UsageKey, UsageRecord> {
        decoded?.let { (from, records) -> if (from === current) return records }
        val records = current.asMap().mapNotNull { (prefKey, value) -> decode(prefKey.name, value) }.toMap()
        decoded = current to records
        return records
    }

    override suspend fun recordOpen(key: UsageKey) {
        mutex.withLock {
            val halfLife = speed().halfLifeDays
            if (halfLife == null) {
                clearPersisted()
            } else if (key.profile != ProfileKind.Private) {
                val now = clock()
                val prefKey = stringPreferencesKey(encode(key))
                store.edit { prefs ->
                    val previous = decodeValue(prefs.asMap()[prefKey])
                        ?.let { UsageDecay.decayed(it, now, halfLife) } ?: 0.0
                    prefs[prefKey] = "${previous + 1}$VALUE_SEPARATOR$now"
                }
            }
        }
    }

    override suspend fun clear() {
        mutex.withLock { clearPersisted() }
    }

    private suspend fun clearPersisted() {
        store.edit { prefs -> prefs.clear() }
    }

    private fun decode(name: String, value: Any?): Pair<UsageKey, UsageRecord>? =
        if (name.startsWith(RECORD_PREFIX)) {
            decodeKey(name)?.let { key ->
                decodeValue(value)?.let { key to it }
            }
        } else {
            null
        }

    private fun decodeValue(value: Any?): UsageRecord? {
        if (value !is String) return null
        val parts = value.split(VALUE_SEPARATOR)
        if (parts.size != VALUE_PART_COUNT) return null
        val score = parts[0].toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0 } ?: return null
        val lastUsedMillis = parts[1].toLongOrNull()?.takeIf { it >= 0 } ?: return null
        return UsageRecord(score = score, lastUsedMillis = lastUsedMillis)
    }

    private fun encode(key: UsageKey): String {
        val raw = "${key.kind.name}\n${key.profile.name}\n${key.id}"
        val encoded = Base64.getUrlEncoder().withoutPadding().encodeToString(raw.toByteArray(Charsets.UTF_8))
        return RECORD_PREFIX + encoded
    }

    private fun decodeKey(name: String): UsageKey? {
        val encoded = name.removePrefix(RECORD_PREFIX)
        val raw = runCatching {
            String(Base64.getUrlDecoder().decode(padded(encoded)), Charsets.UTF_8)
        }.getOrNull() ?: return null
        val parts = raw.split('\n', limit = KEY_PART_COUNT)
        if (parts.size != KEY_PART_COUNT) return null
        val kind = UsageKind.entries.firstOrNull { it.name == parts[0] } ?: return null
        val profile = ProfileKind.entries.firstOrNull { it.name == parts[1] } ?: return null
        if (profile == ProfileKind.Private) return null
        return UsageKey(kind = kind, id = parts[2], profile = profile)
    }

    private fun padded(encoded: String): String =
        encoded + "=".repeat((BASE64_QUANTUM - encoded.length % BASE64_QUANTUM) % BASE64_QUANTUM)
}
