package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h720dp-mdpi")
class ComesFromRowTest {
    @get:Rule
    val compose = createComposeRule()

    private var settled by mutableFloatStateOf(0f)
    private val rowIcon = Rect(Offset(50f, 200f), 20f)

    @Test
    fun `the header starts with its icon on the icon of the row and settles in its own place`() {
        show()
        assertEquals(rowIcon.center, iconCenter())

        settled = 0.5f
        compose.waitForIdle()
        val halfway = iconCenter()

        settled = 1f
        compose.waitForIdle()
        assertEquals(HeaderIconCenter, iconCenter())
        assertEquals((rowIcon.center + HeaderIconCenter) / 2f, halfway)
    }

    @Test
    fun `without the icon of a row the header stays where it is`() {
        show(rowIcon = null)

        assertEquals(HeaderIconCenter, iconCenter())
    }

    private fun show(rowIcon: Rect? = this.rowIcon) = compose.setContent {
        Box(Modifier.offset(x = 10.dp, y = 300.dp)) {
            ComesFromRow(rowIcon = { rowIcon }, settled = { settled }) {
                Box(Modifier.width(300.dp).height(56.dp).testTag(HEADER))
            }
        }
    }

    private fun iconCenter(): Offset {
        val header = compose.onNodeWithTag(HEADER).fetchSemanticsNode().boundsInRoot
        return Offset(header.left + ICON_INSET, header.center.y)
    }

    private companion object {
        const val HEADER = "header"
        const val ICON_INSET = 36f
        val HeaderIconCenter = Offset(10f + ICON_INSET, 300f + 28f)
    }
}
