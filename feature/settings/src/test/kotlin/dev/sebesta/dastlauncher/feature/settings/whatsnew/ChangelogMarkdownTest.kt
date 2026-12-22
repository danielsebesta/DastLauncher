package dev.sebesta.dastlauncher.feature.settings.whatsnew

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ChangelogMarkdownTest {
    @Test
    fun headingsItemsAndBoldTextAreRead() {
        val blocks = ChangelogMarkdown.parse(
            """
            ## New
            - **Setup guide** with live demos
            * A second entry

            ### Fixed ###
            • Bluetooth
            """.trimIndent(),
        )

        assertEquals(
            listOf(
                ChangelogBlock.Heading("New"),
                ChangelogBlock.Item(
                    listOf(ChangelogSpan("Setup guide", bold = true), ChangelogSpan(" with live demos")),
                ),
                ChangelogBlock.Item(listOf(ChangelogSpan("A second entry"))),
                ChangelogBlock.Heading("Fixed"),
                ChangelogBlock.Item(listOf(ChangelogSpan("Bluetooth"))),
            ),
            blocks,
        )
    }

    @Test
    fun aLineInBoldIsAHeading() {
        assertEquals(listOf(ChangelogBlock.Heading("Novinky")), ChangelogMarkdown.parse("**Novinky**"))
        assertEquals(listOf(ChangelogBlock.Heading("Novinky")), ChangelogMarkdown.parse("**Novinky**:"))
    }

    @Test
    fun plainTextOfAnOldReleaseIsOneParagraph() {
        assertEquals(
            listOf(ChangelogBlock.Paragraph(listOf(ChangelogSpan("First line second line")))),
            ChangelogMarkdown.parse("First line\r\nsecond line\r\n"),
        )
    }

    @Test
    fun aWrappedItemStaysOneItem() {
        assertEquals(
            listOf(ChangelogBlock.Item(listOf(ChangelogSpan("A long entry that goes on")))),
            ChangelogMarkdown.parse("- A long entry\n  that goes on"),
        )
    }

    @Test
    fun brokenMarkupIsShownAsText() {
        assertEquals(
            listOf(ChangelogBlock.Paragraph(listOf(ChangelogSpan("2 ** 3 <b>x</b> [a](http://b)")))),
            ChangelogMarkdown.parse("2 ** 3 <b>x</b> [a](http://b)"),
        )
        assertEquals(
            listOf(ChangelogBlock.Paragraph(listOf(ChangelogSpan("#hash -dash")))),
            ChangelogMarkdown.parse("#hash\n-dash"),
        )
    }

    @Test
    fun emptyTextHasNoBlocks() {
        assertTrue(ChangelogMarkdown.parse("").isEmpty())
        assertTrue(ChangelogMarkdown.parse(notes(" ", "", "\t")).isEmpty())
        assertTrue(ChangelogMarkdown.parse("\uFEFF").isEmpty())
    }

    @Test
    fun entriesAreGroupedUnderTheirHeadingAndAnEmptyHeadingIsLeftOut() {
        val text = notes("Intro", "", "## New", "- One", "- Two", "## Fixed")
        val sections = ChangelogSection.of(ChangelogMarkdown.parse(text))

        assertEquals(listOf(null, "New"), sections.map { it.title })
        assertEquals(listOf(1, 2), sections.map { it.entries.size })
    }

    private fun notes(vararg lines: String): String = lines.joinToString("\n")
}
