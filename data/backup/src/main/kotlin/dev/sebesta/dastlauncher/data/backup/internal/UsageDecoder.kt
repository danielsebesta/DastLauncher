package dev.sebesta.dastlauncher.data.backup.internal

import dev.sebesta.dastlauncher.data.backup.UsageKind
import dev.sebesta.dastlauncher.data.backup.UsageRecord

internal fun readUsage(value: JsonValue): ItemRead<UsageRecord> = usageItem(value as? JsonValue.Obj)

internal fun usageItem(obj: JsonValue.Obj?): ItemRead<UsageRecord> {
    val kind = usageKind(obj)
    val key = obj?.string("key")?.takeIf { it.isNotBlank() }
    val profile = if (obj == null) ProfileRead.Bad else readProfile(obj)
    val score = obj?.long("score")
    val lastUsed = obj?.long("lastUsedEpochMillis")
    val numbers = key != null && score != null && lastUsed != null
    val droppable = numbers && kind !is UsageRead.Bad
    val record = keptUsage(profile, kind, key, score, lastUsed)
    return when {
        profile is ProfileRead.Private && droppable -> ItemRead.Drop
        kind is UsageRead.Unknown && droppable -> ItemRead.Drop
        record != null -> ItemRead.Keep(record)
        else -> ItemRead.Invalid
    }
}

private fun keptUsage(
    profile: ProfileRead,
    kind: UsageRead,
    key: String?,
    score: Long?,
    lastUsed: Long?,
): UsageRecord? {
    val publicProfile = profile as? ProfileRead.Public
    val knownKind = kind as? UsageRead.Known
    val values = usageValues(key, score, lastUsed)
    return if (publicProfile != null && knownKind != null && values != null) {
        UsageRecord(
            knownKind.kind,
            values.key,
            publicProfile.kind,
            values.score.coerceAtLeast(0),
            values.lastUsed.coerceAtLeast(0),
        )
    } else {
        null
    }
}

private fun usageValues(key: String?, score: Long?, lastUsed: Long?): UsageValues? = when {
    key == null || score == null -> null
    lastUsed == null -> null
    else -> UsageValues(key, score, lastUsed)
}

private data class UsageValues(val key: String, val score: Long, val lastUsed: Long)

private sealed interface UsageRead {
    data class Known(val kind: UsageKind) : UsageRead

    data object Unknown : UsageRead

    data object Bad : UsageRead
}

private fun usageKind(obj: JsonValue.Obj?): UsageRead {
    val raw = if (obj != null && "kind" in obj.fields) obj.string("kind") else null
    val known = UsageKind.entries.firstOrNull { it.wire == raw }
    val missing = obj == null || "kind" !in obj.fields || raw == null
    return when {
        missing -> UsageRead.Bad
        known == null -> UsageRead.Unknown
        else -> UsageRead.Known(known)
    }
}
