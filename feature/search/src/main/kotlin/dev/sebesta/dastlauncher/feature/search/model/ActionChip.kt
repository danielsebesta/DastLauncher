package dev.sebesta.dastlauncher.feature.search.model

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.data.search.typed.TypedAction
import dev.sebesta.dastlauncher.data.search.typed.TypedValue

/** A chip between the field and the results: what a typed value offers, then one web search per engine. */
@Immutable
internal sealed interface ActionChip {
    val key: String

    data class Typed(val action: TypedAction, val value: TypedValue) : ActionChip {
        override val key: String get() = "typed:${action.name}"
    }

    /** [url] is null for the system's own web search, which takes [text] itself. */
    data class Web(val engineId: String, val engineName: String, val text: String, val url: String?) : ActionChip {
        override val key: String get() = "web:$engineId"
    }
}
