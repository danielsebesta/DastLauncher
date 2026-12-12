package dev.sebesta.dastlauncher.feature.glance.domain

/** Which calendar rule put the occurrence in the slot. */
internal enum class EventProminence {
    Imminent,
    Later,
    AllDay,
}
