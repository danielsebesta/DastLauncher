package dev.sebesta.dastlauncher.feature.search.model

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.data.search.typed.TypedAction
import dev.sebesta.dastlauncher.data.search.typed.TypedValue

@Immutable
internal sealed interface ActionChip {
    val key: String

    data class Typed(val action: TypedAction, val value: TypedValue) : ActionChip {
        override val key: String get() = "typed:${action.name}"

        override fun toString(): String = "Typed(action=$action, value=redacted)"
    }

    data class Web(val engineId: String, val engineName: String, val text: String, val url: String?) : ActionChip {
        override val key: String get() = "web:$engineId"
    }
}
