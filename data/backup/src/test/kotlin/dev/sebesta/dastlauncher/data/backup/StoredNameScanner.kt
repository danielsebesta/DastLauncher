package dev.sebesta.dastlauncher.data.backup

import java.io.File

internal object StoredNameScanner {
    fun scan(root: File): Set<String> = mainSources(root).flatMap { source -> namesIn(source) }.toSet()

    private fun namesIn(source: File): List<String> {
        val text = source.readText()
        val keys = LITERAL_KEY.findAll(text).map { "key:${it.groupValues[1]}" }
        val dynamic = DYNAMIC_KEY.findAll(text).map { "dynamic:${source.name}" }
        val stores = STORE.findAll(text).map { match -> "store:${match.groupValues.drop(1).first { it.isNotEmpty() }}" }
        return (keys + dynamic + stores + columnsIn(text)).toList()
    }

    private fun columnsIn(text: String): List<String> = ENTITY.findAll(text).flatMap { entity ->
        val table = TABLE.find(entity.groupValues[1])?.groupValues?.get(1).orEmpty()
        COLUMN.findAll(constructorOf(text, entity.range.last + 1)).map { "column:$table.${it.groupValues[1]}" }
    }.toList()

    private fun constructorOf(text: String, start: Int): String {
        var depth = 1
        var end = start
        while (depth > 0 && end < text.length) {
            when (text[end]) {
                '(' -> depth++
                ')' -> depth--
            }
            end++
        }
        return text.substring(start, end)
    }

    private fun mainSources(root: File): List<File> = listOf("app", "core", "data", "feature")
        .map { File(root, it) }
        .flatMap { top -> top.walkTopDown().filter { it.isFile && it.extension == "kt" }.toList() }
        .filter { file ->
            val path = file.invariantSeparatorsPath
            "/src/main/" in path && "/build/" !in path
        }

    private const val KEY_TYPES = "(?:boolean|int|long|float|double|string|stringSet|byteArray)PreferencesKey"
    private val LITERAL_KEY = Regex("""$KEY_TYPES\("([^"]+)"\)""")
    private val DYNAMIC_KEY = Regex("""$KEY_TYPES\((?!")""")
    private val STORE = Regex(
        """ResettableStores\.(?:dataStore|database|sharedPreferences)\(([\w.]+)|override val name: String = ([\w.]+)""",
    )
    private val ENTITY = Regex("""@Entity\((.*?)\)\s*(?:internal\s+)?data class \w+\(""", RegexOption.DOT_MATCHES_ALL)
    private val TABLE = Regex("""tableName\s*=\s*"([^"]+)"""")
    private val COLUMN = Regex("""\bval\s+(\w+)\s*:""")
}
