package dev.sebesta.dastlauncher.feature.search.data

import android.app.SearchManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.ContactsContract
import androidx.core.net.toUri
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.sebesta.dastlauncher.data.search.typed.TypedAction
import dev.sebesta.dastlauncher.data.search.typed.TypedValue
import dev.sebesta.dastlauncher.data.search.typed.WebEngine
import dev.sebesta.dastlauncher.feature.search.model.ActionChip
import javax.inject.Inject

/**
 * Runs chips as intents, so the app needs no permission for them: the dialler only opens with the number filled in
 * and never dials, and the browser gets the address. Search text leaves the app only here (rule 65).
 */
internal class IntentChipRunner @Inject constructor(
    @ApplicationContext private val context: Context,
) : ChipRunner {
    override fun run(chip: ActionChip): Boolean = start(intentFor(chip)) || fallbackFor(chip)?.let(::start) == true

    private fun start(intent: Intent): Boolean = try {
        context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        true
    } catch (_: ActivityNotFoundException) {
        false
    } catch (_: SecurityException) {
        false
    }

    /** No app answers the system web search: the text goes to the default engine's address in the browser instead. */
    private fun fallbackFor(chip: ActionChip): Intent? =
        (chip as? ActionChip.Web)?.takeIf { it.url == null }?.let {
            viewIntent(WebEngine.Default.urlFor(it.text).orEmpty())
        }

    private fun intentFor(chip: ActionChip): Intent = when (chip) {
        is ActionChip.Typed -> typedIntent(chip.action, chip.value)
        is ActionChip.Web -> webIntent(chip)
    }

    private fun webIntent(chip: ActionChip.Web): Intent =
        if (chip.url == null) {
            Intent(Intent.ACTION_WEB_SEARCH).putExtra(SearchManager.QUERY, chip.text)
        } else {
            viewIntent(chip.url)
        }

    private fun viewIntent(url: String): Intent =
        Intent(Intent.ACTION_VIEW, url.toUri()).addCategory(Intent.CATEGORY_BROWSABLE)

    private fun typedIntent(action: TypedAction, value: TypedValue): Intent = when (action) {
        TypedAction.Call -> Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", value.target, null))
        TypedAction.Message -> Intent(Intent.ACTION_SENDTO, Uri.fromParts("smsto", value.target, null))
        TypedAction.Email -> Intent(Intent.ACTION_SENDTO, Uri.fromParts("mailto", value.target, null))
        TypedAction.Open -> Intent(Intent.ACTION_VIEW, value.target.toUri())
        TypedAction.AddContact -> addContactIntent(value)
    }

    private fun addContactIntent(value: TypedValue): Intent {
        val intent = Intent(Intent.ACTION_INSERT, ContactsContract.Contacts.CONTENT_URI)
        return when (value) {
            is TypedValue.PhoneNumber -> intent.putExtra(ContactsContract.Intents.Insert.PHONE, value.target)
            is TypedValue.EmailAddress -> intent.putExtra(ContactsContract.Intents.Insert.EMAIL, value.target)
            is TypedValue.Url -> intent
        }
    }

    /** What the action is applied to. A phone number keeps digits and a leading plus: the rest is how it was typed. */
    private val TypedValue.target: String
        get() = when (this) {
            is TypedValue.PhoneNumber -> number.filterIndexed { index, c -> c.isDigit() || (index == 0 && c == '+') }
            is TypedValue.EmailAddress -> address
            is TypedValue.Url -> url
        }
}
