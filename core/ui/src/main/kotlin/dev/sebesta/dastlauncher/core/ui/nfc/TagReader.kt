package dev.sebesta.dastlauncher.core.ui.nfc

import android.app.Activity
import android.nfc.NfcAdapter
import android.nfc.Tag
import android.os.Bundle

class TagReader(
    private val activity: Activity,
    private val ignoreAfterRead: Boolean = false,
    private val onTag: (String) -> Unit,
) : NfcAdapter.ReaderCallback {
    private val adapter: NfcAdapter? = NfcAdapter.getDefaultAdapter(activity)

    var isRunning: Boolean = false
        private set

    fun start(): Boolean {
        if (isRunning) return true
        val adapter = adapter ?: return false
        if (!adapter.isEnabled) return false
        val options = Bundle().apply {
            putInt(NfcAdapter.EXTRA_READER_PRESENCE_CHECK_DELAY, PRESENCE_CHECK_DELAY_MS)
        }
        val started = runCatching {
            adapter.enableReaderMode(
                activity,
                this,
                NfcAdapter.FLAG_READER_NFC_A or NfcAdapter.FLAG_READER_NFC_B or
                    NfcAdapter.FLAG_READER_NFC_F or NfcAdapter.FLAG_READER_NFC_V or
                    NfcAdapter.FLAG_READER_SKIP_NDEF_CHECK,
                options,
            )
        }.isSuccess
        isRunning = started
        return started
    }

    fun stop() {
        if (!isRunning) return
        isRunning = false
        try {
            adapter?.disableReaderMode(activity)
        } catch (_: IllegalStateException) {
        }
    }

    override fun onTagDiscovered(tag: Tag) {
        val id = tag.id?.joinToString(separator = "") { byte -> "%02x".format(byte) }
        if (id.isNullOrBlank()) return
        if (ignoreAfterRead) runCatching { adapter?.ignore(tag, IGNORE_MS, null, null) }
        onTag(id)
    }

    private companion object {
        const val PRESENCE_CHECK_DELAY_MS: Int = 1_000
        const val IGNORE_MS: Int = 1_000
    }
}
