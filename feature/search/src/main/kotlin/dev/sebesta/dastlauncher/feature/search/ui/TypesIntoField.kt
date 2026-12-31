package dev.sebesta.dastlauncher.feature.search.ui

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.placeCursorAtEnd
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import dev.sebesta.dastlauncher.feature.search.SearchKey

internal fun Modifier.typesIntoField(fieldState: TextFieldState, field: FocusRequester): Modifier =
    onKeyEvent { event ->
        val typed = if (event.type == KeyEventType.KeyDown) SearchKey.initialTextFor(event.nativeKeyEvent) else null
        if (typed == null) return@onKeyEvent false
        field.requestFocus()
        fieldState.edit {
            append(typed)
            placeCursorAtEnd()
        }
        true
    }
