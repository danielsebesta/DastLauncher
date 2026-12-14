package dev.sebesta.dastlauncher.data.widgets

/**
 * Plain text a later backup codec can embed.
 * Keys are the backup fields from the widgets spec. Unknown keys are ignored so a newer file still reads.
 * Private Space records are dropped on write and on read.
 */
object WidgetBackupText {
    fun encode(records: List<SavedWidgetRecord>): String = buildString {
        append(FORMAT_NAME)
        append(' ')
        append(FORMAT_VERSION)
        append('\n')
        records.forEach { record -> appendRecord(this, record) }
    }

    fun decode(text: String): List<SavedWidgetRecord> {
        val lines = text.lineSequence().map { it.trimEnd('\r') }.toList()
        if (!supportedHeader(lines.firstOrNull())) return emptyList()
        val records = mutableListOf<SavedWidgetRecord>()
        var index = 1
        while (index < lines.size) {
            if (lines[index] != RECORD_MARKER) {
                index += 1
                continue
            }
            val fields = linkedMapOf<String, String>()
            index = readFields(lines, index + 1, fields)
            parseRecord(fields)?.let(records::add)
        }
        return records
    }
}

private const val FORMAT_NAME = "dastlauncher-widget-record"
private const val FORMAT_VERSION = 1
private const val RECORD_MARKER = "record"
private const val ESCAPE_PREFIX_LENGTH = 2
private const val HEADER_PARTS = 2

private fun appendRecord(builder: StringBuilder, record: SavedWidgetRecord) {
    val profileWire = when (record.profileKind) {
        WidgetProfileKind.Personal -> "personal"
        WidgetProfileKind.Work -> "work"
        WidgetProfileKind.PrivateSpace -> return
    }
    builder.append(RECORD_MARKER)
    builder.append('\n')
    builder.appendField("providerPackage", record.provider.packageName)
    builder.appendField("providerClass", record.provider.className)
    builder.appendField("profileKind", profileWire)
    builder.appendField("surface", wireSurface(record.surface))
    builder.appendField("hostAppKey", record.hostAppKey.orEmpty())
    builder.appendField("stackId", record.stackId.orEmpty())
    builder.appendField("stackOrder", record.stackOrder?.toString().orEmpty())
    builder.appendField("heightDp", record.heightDp.toString())
    builder.appendField("savedLabel", record.savedLabel)
    builder.appendField("fillsScreen", if (record.fillsScreen) "true" else "false")
}

private fun StringBuilder.appendField(key: String, value: String) {
    append(key)
    append('=')
    append(escape(value))
    append('\n')
}

private fun wireSurface(surface: WidgetSurface): String = when (surface) {
    WidgetSurface.HomeInline -> "home_inline"
    WidgetSurface.WidgetPage -> "widget_page"
    WidgetSurface.AppSheet -> "app_sheet"
}

private fun supportedHeader(line: String?): Boolean {
    val parts = line?.trim()?.split(' ').orEmpty()
    val named = parts.size == HEADER_PARTS && parts.getOrNull(0) == FORMAT_NAME
    val version = parts.getOrNull(1)?.toIntOrNull()
    return named && version != null && version >= FORMAT_VERSION
}

private fun readFields(lines: List<String>, start: Int, fields: MutableMap<String, String>): Int {
    var index = start
    while (index < lines.size) {
        val line = lines[index]
        if (line == RECORD_MARKER || line.isBlank()) break
        val separator = line.indexOf('=')
        if (separator > 0) {
            fields[line.substring(0, separator)] = unescape(line.substring(separator + 1))
        }
        index += 1
    }
    return index
}

private fun parseRecord(fields: Map<String, String>): SavedWidgetRecord? {
    val packageName = fields["providerPackage"]?.takeIf { it.isNotBlank() }
    val className = fields["providerClass"]?.takeIf { it.isNotBlank() }
    val profileKind = profileKindFromWire(fields["profileKind"])?.takeUnless {
        it == WidgetProfileKind.PrivateSpace
    }
    val surface = surfaceFromWire(fields["surface"])
    val heightDp = fields["heightDp"]?.toIntOrNull()?.takeIf { it > 0 }
    val savedLabel = fields["savedLabel"]?.takeIf { it.isNotBlank() }
    val placed = placement(surface, fields)
    return when {
        packageName == null || className == null || profileKind == null -> null

        surface == null || heightDp == null || savedLabel == null -> null

        placed == null -> null

        else -> SavedWidgetRecord(
            provider = WidgetProviderIdentity(packageName = packageName, className = className),
            profileKind = profileKind,
            surface = surface,
            hostAppKey = placed.hostAppKey,
            stackId = placed.stackId,
            stackOrder = placed.stackOrder,
            heightDp = heightDp,
            savedLabel = savedLabel,
            fillsScreen = fields["fillsScreen"] == "true",
        )
    }
}

private data class RecordPlacement(
    val hostAppKey: String?,
    val stackId: String?,
    val stackOrder: Int?,
)

private fun placement(surface: WidgetSurface?, fields: Map<String, String>): RecordPlacement? {
    val hostAppKey = fields["hostAppKey"]?.takeIf { it.isNotBlank() }
    val stackId = fields["stackId"]?.takeIf { it.isNotBlank() }
    val stackOrderWire = fields["stackOrder"]
    val stackOrder = stackOrderWire?.takeIf { it.isNotBlank() }?.toIntOrNull()
    val stackOrderInvalid = stackOrderWire?.isNotBlank() == true && stackOrder == null
    val appSheetHasStack = surface == WidgetSurface.AppSheet && (stackId != null || stackOrder != null)
    val orderWithoutStack = surface != WidgetSurface.AppSheet && stackId == null && stackOrder != null
    val stackOrderOutOfRange = stackId != null && (stackOrder == null || stackOrder < 0)
    val stackRejected = appSheetHasStack || orderWithoutStack || stackOrderOutOfRange
    if (surface == null || stackOrderInvalid || stackRejected) return null
    return if (surface == WidgetSurface.AppSheet) {
        RecordPlacement(hostAppKey = hostAppKey, stackId = null, stackOrder = null)
    } else {
        RecordPlacement(hostAppKey = null, stackId = stackId, stackOrder = stackOrder)
    }
}

private fun profileKindFromWire(wire: String?): WidgetProfileKind? = when (wire) {
    "personal" -> WidgetProfileKind.Personal
    "work" -> WidgetProfileKind.Work
    "private" -> WidgetProfileKind.PrivateSpace
    else -> null
}

private fun surfaceFromWire(wire: String?): WidgetSurface? = when (wire) {
    "home_inline" -> WidgetSurface.HomeInline
    "widget_page" -> WidgetSurface.WidgetPage
    "app_sheet" -> WidgetSurface.AppSheet
    else -> null
}

private fun escape(value: String): String = buildString(value.length) {
    value.forEach { character ->
        when (character) {
            '\\' -> append("\\\\")
            '\n' -> append("\\n")
            '\r' -> append("\\r")
            else -> append(character)
        }
    }
}

private fun unescape(value: String): String = buildString(value.length) {
    var index = 0
    while (index < value.length) {
        val character = value[index]
        if (character == '\\' && index + 1 < value.length) {
            when (value[index + 1]) {
                '\\' -> append('\\')
                'n' -> append('\n')
                'r' -> append('\r')
                else -> append(value[index + 1])
            }
            index += ESCAPE_PREFIX_LENGTH
        } else {
            append(character)
            index += 1
        }
    }
}
