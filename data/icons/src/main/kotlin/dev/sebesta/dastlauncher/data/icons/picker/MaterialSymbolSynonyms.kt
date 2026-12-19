package dev.sebesta.dastlauncher.data.icons.picker

import android.content.pm.ApplicationInfo

/**
 * Extra search words for the bundled symbols, beyond the localised label and the glyph's own name.
 *
 * These are language-neutral keywords in the upstream Material Symbols tag style: they make "wallet",
 * "bank" and "money" all find the wallet glyph whichever language the launcher speaks, the same way the
 * search synonym strings keep English terms beside the localised ones. Localised synonyms join them from
 * string resources when the picker UI resolves labels; this table is the floor that always works.
 *
 * Category words are a weak signal only: [categoryTerms] boosts symbols of the app's category in picker
 * search, it never filters anything out, because category coverage depends on the app's developer.
 */
object MaterialSymbolSynonyms {
    private val bySymbol: Map<String, List<String>> = mapOf(
        "phone" to listOf("call", "dialer", "telephone", "handset"),
        "call" to listOf("phone", "dial", "ring"),
        "mail" to listOf("email", "inbox", "letter", "message"),
        "chat" to listOf("message", "messenger", "talk", "bubble", "sms"),
        "public" to listOf("browser", "web", "globe", "internet", "world"),
        "language" to listOf("translate", "globe", "locale"),
        "photo_camera" to listOf("camera", "photo", "lens"),
        "photo_library" to listOf("gallery", "photos", "album", "pictures"),
        "image" to listOf("picture", "photo", "wallpaper"),
        "map" to listOf("maps", "navigation", "directions", "place"),
        "pin_drop" to listOf("location", "pin", "place", "marker"),
        "calendar_today" to listOf("calendar", "date", "event", "agenda"),
        "schedule" to listOf("clock", "time", "alarm", "timer"),
        "music_note" to listOf("music", "song", "audio", "player"),
        "movie" to listOf("video", "film", "cinema", "player"),
        "sticky_note_2" to listOf("notes", "note", "memo", "sticky"),
        "checklist" to listOf("tasks", "todo", "list", "check"),
        "account_balance_wallet" to listOf("wallet", "money", "bank", "pay"),
        "account_balance" to listOf("bank", "money", "finance", "building"),
        "shopping_cart" to listOf("shopping", "cart", "store", "shop", "buy"),
        "settings" to listOf("gear", "options", "preferences", "config"),
        "wb_sunny" to listOf("weather", "sun", "sunny", "forecast"),
        "cloud" to listOf("weather", "cloudy", "storage", "drive", "sync"),
        "sports_esports" to listOf("games", "game", "controller", "play"),
        "terminal" to listOf("console", "shell", "code", "command"),
        "folder" to listOf("files", "file", "directory", "documents"),
        "lock" to listOf("security", "password", "private", "locked"),
        "shield" to listOf("security", "antivirus", "protection", "accessibility", "vpn"),
        "monitor_heart" to listOf("health", "heart", "pulse", "medical"),
        "fitness_center" to listOf("fitness", "gym", "workout", "sport", "exercise"),
        "menu_book" to listOf("book", "reading", "ebook", "library"),
        "newspaper" to listOf("news", "press", "articles", "feed"),
        "radio" to listOf("radio", "broadcast", "fm", "podcast"),
        "mic" to listOf("microphone", "voice", "record", "recorder"),
        "headphones" to listOf("headphones", "audio", "music", "earbuds", "headset"),
        "calculate" to listOf("calculator", "maths", "math", "calc"),
        "download" to listOf("download", "save", "install"),
        "upload" to listOf("upload", "send", "share", "cloud"),
        "share" to listOf("share", "send", "forward"),
        "search" to listOf("search", "find", "magnifier", "lookup"),
        "home" to listOf("home", "house", "launcher", "main"),
        "star" to listOf("star", "favourite", "favorite", "bookmark"),
        "favorite" to listOf("heart", "favourite", "favorite", "like"),
        "business_center" to listOf("work", "business", "briefcase", "job", "office"),
        "school" to listOf("school", "education", "study", "learn", "university"),
        "flight" to listOf("flight", "plane", "travel", "airplane", "airport"),
        "directions_car" to listOf("car", "drive", "driving", "vehicle"),
        "directions_bus" to listOf("bus", "transit", "transport", "coach"),
        "directions_train" to listOf("train", "rail", "transit", "transport", "metro"),
        "restaurant" to listOf("restaurant", "food", "eat", "dining", "fork"),
        "local_cafe" to listOf("cafe", "coffee", "tea", "drink"),
        "science" to listOf("science", "lab", "flask", "experiment", "chemistry"),
        "translate" to listOf("translate", "language", "dictionary"),
        "vpn_key" to listOf("key", "password", "vpn", "login", "security"),
        "savings" to listOf("savings", "piggy", "money", "bank", "save"),
        "credit_card" to listOf("card", "payment", "pay", "bank", "money"),
        "receipt_long" to listOf("receipt", "bill", "invoice", "order"),
        "qr_code_2" to listOf("qr", "code", "barcode"),
        "qr_code_scanner" to listOf("qr", "scanner", "scan", "barcode", "camera"),
        "restart_alt" to listOf("restart", "reset", "reload", "refresh", "reboot"),
    )

    /** The keyword synonyms of one symbol, empty when it has none beyond its name and label. */
    fun synonymsOf(symbolName: String): List<String> = bySymbol[symbolName].orEmpty()

    /**
     * Words that weakly boost picker results for an app of [category]: searching "music" in the picker
     * for an audio app ranks music glyphs first, but every other glyph stays reachable. Localised
     * category words join these from resources in the UI; an undefined category boosts nothing.
     */
    fun categoryTerms(category: Int?): List<String> = when (category) {
        ApplicationInfo.CATEGORY_GAME -> listOf("games", "game", "play", "controller")
        ApplicationInfo.CATEGORY_AUDIO -> listOf("music", "audio", "song", "radio", "podcast")
        ApplicationInfo.CATEGORY_VIDEO -> listOf("video", "movie", "film", "player")
        ApplicationInfo.CATEGORY_IMAGE -> listOf("photo", "gallery", "image", "camera", "pictures")
        ApplicationInfo.CATEGORY_SOCIAL -> listOf("chat", "message", "social", "talk")
        ApplicationInfo.CATEGORY_NEWS -> listOf("news", "newspaper", "articles", "feed")
        ApplicationInfo.CATEGORY_MAPS -> listOf("map", "navigation", "directions", "location", "travel")
        ApplicationInfo.CATEGORY_PRODUCTIVITY -> listOf("tasks", "notes", "calendar", "work", "documents")
        ApplicationInfo.CATEGORY_ACCESSIBILITY -> listOf("accessibility", "shield", "health", "assist")
        else -> emptyList()
    }
}
