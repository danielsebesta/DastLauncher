package dev.sebesta.dastlauncher.data.icons.symbols

/** An intent shape used only to classify a launchable package's standard app family. */
internal data class SymbolIntentQuery(
    val action: String,
    val data: String? = null,
    val mimeType: String? = null,
    val symbol: String,
)

/** Package-specific PackageManager query boundary, fakeable in classifier tests. */
internal fun interface SymbolIntentResolver {
    fun canResolve(packageName: String, query: SymbolIntentQuery): Boolean
}

/**
 * Maps standard app intents to bundled glyphs, in order: dial→phone, SMS→chat, mail→mail, web→public,
 * camera→photo_camera, contacts→call, calendar→calendar_today, geo→map, image→photo_library,
 * audio→music_note, video→movie, alarms→schedule, documents→folder and settings→settings.
 * All symbols are verified against the shipped 59-glyph catalog by the resolver contract.
 */
internal class MaterialSymbolIntentClassifier(
    private val resolver: SymbolIntentResolver,
) {
    private val cache = mutableMapOf<String, String?>()

    @Synchronized
    fun symbolFor(packageName: String): String? =
        if (packageName in cache) {
            cache[packageName]
        } else {
            queries.firstOrNull { query -> resolver.canResolve(packageName, query) }?.symbol.also { result ->
                cache[packageName] = result
            }
        }

    @Synchronized
    fun forget(packageName: String) {
        cache.remove(packageName)
    }

    private companion object {
        val queries = listOf(
            SymbolIntentQuery("android.intent.action.DIAL", symbol = "phone"),
            SymbolIntentQuery("android.intent.action.SENDTO", data = "smsto:", symbol = "chat"),
            SymbolIntentQuery("android.intent.action.SENDTO", data = "mailto:", symbol = "mail"),
            SymbolIntentQuery("android.intent.action.VIEW", data = "https:", symbol = "public"),
            SymbolIntentQuery("android.media.action.IMAGE_CAPTURE", symbol = "photo_camera"),
            SymbolIntentQuery("android.intent.action.VIEW", data = "content://contacts/people", symbol = "call"),
            SymbolIntentQuery(
                "android.intent.action.VIEW",
                data = "content://com.android.calendar/events",
                symbol = "calendar_today",
            ),
            SymbolIntentQuery("android.intent.action.VIEW", data = "geo:", symbol = "map"),
            SymbolIntentQuery("android.intent.action.GET_CONTENT", mimeType = "image/*", symbol = "photo_library"),
            SymbolIntentQuery("android.intent.action.GET_CONTENT", mimeType = "audio/*", symbol = "music_note"),
            SymbolIntentQuery("android.intent.action.GET_CONTENT", mimeType = "video/*", symbol = "movie"),
            SymbolIntentQuery("android.intent.action.SHOW_ALARMS", symbol = "schedule"),
            SymbolIntentQuery("android.intent.action.OPEN_DOCUMENT", mimeType = "*/*", symbol = "folder"),
            SymbolIntentQuery("android.settings.SETTINGS", symbol = "settings"),
        )
    }
}
