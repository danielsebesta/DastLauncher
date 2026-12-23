package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

internal class ReplyDraft {
    var text by mutableStateOf("")

    var isOpen by mutableStateOf(false)
        private set

    fun start(suggestion: String) {
        text = suggestion
        isOpen = true
    }

    fun open() {
        isOpen = true
    }

    fun close() {
        isOpen = false
    }

    fun finish() {
        text = ""
        isOpen = false
    }

    override fun toString(): String = "ReplyDraft(textChars=${text.length}, isOpen=$isOpen)"
}
