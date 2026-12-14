package dev.sebesta.dastlauncher.data.icons.symbols

import androidx.annotation.StringRes
import dev.sebesta.dastlauncher.data.icons.R

/**
 * Bundled Material Symbols Rounded glyphs (subset in `res/font/material_symbols_rounded_subset.ttf`).
 * [name] is the catalog id; it may differ from the upstream glyph name where noted in ASSET-NOTES.
 */
object MaterialSymbolCatalog {
    data class Entry(
        val name: String,
        val codepoint: Int,
        @StringRes val labelRes: Int,
    )

    private val entries: List<Entry> = listOf(
        Entry("phone", 0xE61D, R.string.material_symbol_phone),
        Entry("call", 0xE0B0, R.string.material_symbol_call),
        Entry("mail", 0xE0BE, R.string.material_symbol_mail),
        Entry("chat", 0xE0B7, R.string.material_symbol_chat),
        Entry("public", 0xE80B, R.string.material_symbol_public),
        Entry("language", 0xE894, R.string.material_symbol_language),
        Entry("photo_camera", 0xE3B0, R.string.material_symbol_photo_camera),
        Entry("photo_library", 0xE413, R.string.material_symbol_photo_library),
        Entry("image", 0xE251, R.string.material_symbol_image),
        Entry("map", 0xE55B, R.string.material_symbol_map),
        Entry("pin_drop", 0xE55E, R.string.material_symbol_pin_drop),
        Entry("calendar_today", 0xE935, R.string.material_symbol_calendar_today),
        Entry("schedule", 0xE192, R.string.material_symbol_schedule),
        Entry("music_note", 0xE3A1, R.string.material_symbol_music_note),
        Entry("movie", 0xE02C, R.string.material_symbol_movie),
        Entry("sticky_note_2", 0xF1FC, R.string.material_symbol_sticky_note_2),
        Entry("checklist", 0xE6B1, R.string.material_symbol_checklist),
        Entry("account_balance_wallet", 0xE850, R.string.material_symbol_account_balance_wallet),
        Entry("account_balance", 0xE84F, R.string.material_symbol_account_balance),
        Entry("shopping_cart", 0xE547, R.string.material_symbol_shopping_cart),
        Entry("settings", 0xE8B8, R.string.material_symbol_settings),
        Entry("wb_sunny", 0xE430, R.string.material_symbol_wb_sunny),
        Entry("cloud", 0xE2BD, R.string.material_symbol_cloud),
        Entry("sports_esports", 0xE6EC, R.string.material_symbol_sports_esports),
        Entry("terminal", 0xEB8E, R.string.material_symbol_terminal),
        Entry("folder", 0xE2C7, R.string.material_symbol_folder),
        Entry("lock", 0xE88D, R.string.material_symbol_lock),
        Entry("shield", 0xE75B, R.string.material_symbol_shield),
        Entry("monitor_heart", 0xEAA2, R.string.material_symbol_monitor_heart),
        Entry("fitness_center", 0xEB43, R.string.material_symbol_fitness_center),
        Entry("menu_book", 0xEA19, R.string.material_symbol_menu_book),
        Entry("newspaper", 0xEB81, R.string.material_symbol_newspaper),
        Entry("radio", 0xE03E, R.string.material_symbol_radio),
        Entry("mic", 0xE029, R.string.material_symbol_mic),
        Entry("headphones", 0xE310, R.string.material_symbol_headphones),
        Entry("calculate", 0xEA5F, R.string.material_symbol_calculate),
        Entry("download", 0xE171, R.string.material_symbol_download),
        Entry("upload", 0xE2C6, R.string.material_symbol_upload),
        Entry("share", 0xE80D, R.string.material_symbol_share),
        Entry("search", 0xE8B6, R.string.material_symbol_search),
        Entry("home", 0xE88A, R.string.material_symbol_home),
        Entry("star", 0xE838, R.string.material_symbol_star),
        Entry("favorite", 0xE87D, R.string.material_symbol_favorite),
        Entry("business_center", 0xEB3F, R.string.material_symbol_business_center),
        Entry("school", 0xE80C, R.string.material_symbol_school),
        Entry("flight", 0xE539, R.string.material_symbol_flight),
        Entry("directions_car", 0xE531, R.string.material_symbol_directions_car),
        Entry("directions_bus", 0xE530, R.string.material_symbol_directions_bus),
        Entry("directions_train", 0xE570, R.string.material_symbol_directions_train),
        Entry("restaurant", 0xE56C, R.string.material_symbol_restaurant),
        Entry("local_cafe", 0xE541, R.string.material_symbol_local_cafe),
        Entry("science", 0xEA4B, R.string.material_symbol_science),
        Entry("translate", 0xE8E2, R.string.material_symbol_translate),
        Entry("vpn_key", 0xE0DA, R.string.material_symbol_vpn_key),
        Entry("savings", 0xE2EB, R.string.material_symbol_savings),
        Entry("credit_card", 0xE870, R.string.material_symbol_credit_card),
        Entry("receipt_long", 0xEF6E, R.string.material_symbol_receipt_long),
        Entry("qr_code_2", 0xE00A, R.string.material_symbol_qr_code_2),
        Entry("qr_code_scanner", 0xF206, R.string.material_symbol_qr_code_scanner),
        Entry("restart_alt", 0xF053, R.string.material_symbol_restart_alt),
    )

    private val byName = entries.associateBy { it.name }

    fun all(): List<Entry> = entries

    fun codepointOf(name: String): Int? = byName[name]?.codepoint

    fun contains(name: String): Boolean = name in byName
}
