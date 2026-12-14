package dev.sebesta.dastlauncher.feature.search.data

import dev.sebesta.dastlauncher.data.search.ContactsPermission
import dev.sebesta.dastlauncher.data.search.preferences.SearchOptionPreferences
import dev.sebesta.dastlauncher.feature.search.model.SearchBanner
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

/**
 * The contacts card, shown while `READ_CONTACTS` is missing and contacts search is still on. Turn off writes the same
 * option the field menu reads, so the card stays gone across a restart (rule 68).
 */
internal class ContactsBannerSource @Inject constructor(
    private val permission: ContactsPermission,
    private val options: SearchOptionPreferences,
) : SearchBannerSource {
    override val banners: Flow<List<SearchBanner>> = combine(permission.granted, options.contacts) { granted, on ->
        if (granted || !on) emptyList() else listOf(SearchBanner.Contacts)
    }

    /** The screen asks for the permission itself, so Allow only reads the answer here. */
    override fun confirm(banner: SearchBanner) {
        if (banner == SearchBanner.Contacts) permission.refresh()
    }

    override suspend fun dismiss(banner: SearchBanner) {
        if (banner == SearchBanner.Contacts) options.setContacts(false)
    }

    override fun refresh() = permission.refresh()
}
