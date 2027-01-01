package dev.sebesta.dastlauncher.data.widgets

import org.junit.Assert.assertEquals

internal const val PLACED_ID = 11
internal const val ACTIVE_PENDING_ID = 12
internal const val ABANDONED_PENDING_ID = 13
internal const val UNKNOWN_HOST_ID = 14

internal fun assertRecovery(
    name: String,
    observation: WidgetObservation,
    expected: WidgetRecovery,
) {
    assertEquals(name, expected, WidgetRecoveryDecision.of(WidgetProfileKind.Personal, observation))
}
