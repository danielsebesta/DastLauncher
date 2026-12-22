package dev.sebesta.dastlauncher.feature.settings.whatsnew

internal object ChangelogMarkdown {
    private const val BOLD = "**"
    private const val BYTE_ORDER_MARK = "\uFEFF"
    private val heading = Regex("""^#{1,6}\s+(.+?)\s*#*$""")
    private val boldLine = Regex("""^\*\*([^*]+)\*\*:?$""")
    private val item = Regex("""^[-*•]\s+(.+)$""")

    fun parse(text: String): List<ChangelogBlock> {
        val draft = Draft()
        text.removePrefix(BYTE_ORDER_MARK).lineSequence().map { it.trim() }.forEach { line ->
            val title = (heading.matchEntire(line) ?: boldLine.matchEntire(line))?.groupValues?.get(1)
            val entry = item.matchEntire(line)?.groupValues?.get(1)
            when {
                line.isEmpty() -> draft.close()
                title != null -> draft.heading(title.replace(BOLD, ""))
                entry != null -> draft.item(entry)
                else -> draft.text(line)
            }
        }
        return draft.finished()
    }

    private class Draft {
        private val blocks = mutableListOf<ChangelogBlock>()
        private val open = StringBuilder()
        private var openIsItem = false

        fun heading(title: String) {
            close()
            blocks += ChangelogBlock.Heading(title)
        }

        fun item(text: String) {
            close()
            openIsItem = true
            open.append(text)
        }

        fun text(line: String) {
            if (open.isNotEmpty()) open.append(' ')
            open.append(line)
        }

        fun close() {
            if (open.isNotBlank()) {
                val spans = spans(open.toString())
                blocks += if (openIsItem) ChangelogBlock.Item(spans) else ChangelogBlock.Paragraph(spans)
            }
            open.clear()
            openIsItem = false
        }

        fun finished(): List<ChangelogBlock> {
            close()
            return blocks
        }
    }

    private fun spans(text: String): List<ChangelogSpan> {
        val spans = mutableListOf<ChangelogSpan>()
        var at = 0
        while (at < text.length) {
            val start = text.indexOf(BOLD, at)
            val end = if (start < 0) -1 else text.indexOf(BOLD, start + BOLD.length)
            if (end < 0) break
            if (start > at) spans += ChangelogSpan(text.substring(at, start))
            val bold = text.substring(start + BOLD.length, end)
            if (bold.isNotEmpty()) spans += ChangelogSpan(bold, bold = true)
            at = end + BOLD.length
        }
        if (at < text.length) spans += ChangelogSpan(text.substring(at))
        return spans
    }
}
