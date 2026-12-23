package dev.sebesta.dastlauncher.data.notifications

import android.os.Bundle

internal fun Bundle?.text(key: String): String =
    this?.let { runCatching { it.getCharSequence(key)?.toString() }.getOrNull() }.orEmpty()
