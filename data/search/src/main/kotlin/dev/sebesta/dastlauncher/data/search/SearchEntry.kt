package dev.sebesta.dastlauncher.data.search

import dev.sebesta.dastlauncher.data.usage.ProfileKind
import dev.sebesta.dastlauncher.data.usage.UsageKey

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
    val launchScore: Double? = null,
    val isFavourite: Boolean = false,
    val timeOrder: Long = 0,
    val photoUri: String? = null,
    val photoId: String? = null,
)
