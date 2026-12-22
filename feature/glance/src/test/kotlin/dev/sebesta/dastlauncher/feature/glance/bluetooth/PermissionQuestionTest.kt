package dev.sebesta.dastlauncher.feature.glance.bluetooth

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PermissionQuestionTest {
    private fun asked(explainableBefore: Boolean) =
        PermissionQuestion().apply { asked(explainableBefore, nowMillis = 1_000L) }

    @Test
    fun aFirstDenialMayBeAskedAgain() = assertTrue(asked(explainableBefore = false).canAskAgain(explainableNow = true))

    @Test
    fun aDismissedDialogMayBeAskedAgain() {
        val question = asked(explainableBefore = false)

        assertTrue(question.dialogShown(explainableNow = false, nowMillis = 3_000L))
        assertTrue(question.canAskAgain(explainableNow = false))
    }

    @Test
    fun aSecondDenialIsFinal() = assertFalse(asked(explainableBefore = true).canAskAgain(explainableNow = false))

    @Test
    fun anInstantAnswerMeansNoDialogWasShown() =
        assertFalse(asked(explainableBefore = false).dialogShown(explainableNow = false, nowMillis = 1_020L))
}
