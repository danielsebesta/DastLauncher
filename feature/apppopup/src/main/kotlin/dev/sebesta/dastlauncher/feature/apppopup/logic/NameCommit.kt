package dev.sebesta.dastlauncher.feature.apppopup.logic

internal sealed interface NameCommit {
    data class Rename(val name: String) : NameCommit

    data object Reset : NameCommit
}
