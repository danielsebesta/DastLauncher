package dev.sebesta.dastlauncher.data.search

import dev.sebesta.dastlauncher.data.usage.ProfileKind
import dev.sebesta.dastlauncher.data.usage.UsageKey

/**
 * One searchable item: an app, shortcut, setting, contact, event or file. Providers build entries; the engine
 * normalises, matches and ranks them.
 *
 * @property id unique within [source]; the last tie-break of a ranking, so the order is the same on every run
 * @property title the shown name; field 0 of a match
 * @property subtitle a second line for the row, such as a contact's main number or a shortcut's app; never matched
 * @property fields further texts that find the item (original name, other name order, package name, synonyms)
 * @property usageKey where the item's openings are counted, or null when they are not
 * @property boosted a favourite app or a starred contact, never below usage level 1
 * @property timeOrder for calendar and file rows, ascending: soonest first, or newest first when negated
 * @property photoUri an optional contact photo URI held in memory only
 * @property photoId an optional contact photo row id used to key the in-memory photo cache
 */
class SearchEntry(
    val source: SearchSource,
    val id: String,
    val title: String,
    val subtitle: String? = null,
    val fields: List<SearchField> = emptyList(),
    val usageKey: UsageKey? = null,
    val profile: ProfileKind = ProfileKind.Personal,
    val hidden: HiddenLevel = HiddenLevel.Everywhere,
    val availability: Availability = Availability.Available,
    val boosted: Boolean = false,
    val timeOrder: Long = 0,
    val photoUri: String? = null,
    val photoId: String? = null,
)
