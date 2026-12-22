package dev.sebesta.dastlauncher.feature.glance.bluetooth

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothProfile
import android.content.Context
import android.os.Build
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume
import kotlin.time.Duration.Companion.seconds

internal class ConnectedProfileReader(private val context: Context, private val adapter: BluetoothAdapter) {
    suspend fun connected(): List<BluetoothDevice> = coroutineScope {
        profiles().map { profile -> async { withTimeoutOrNull(ANSWER_LIMIT) { connectedTo(profile) }.orEmpty() } }
            .awaitAll()
            .flatten()
    }

    private suspend fun connectedTo(profile: Int): List<BluetoothDevice> = suspendCancellableCoroutine { answer ->
        val listener = object : BluetoothProfile.ServiceListener {
            override fun onServiceConnected(profile: Int, proxy: BluetoothProfile) {
                val devices = try {
                    proxy.connectedDevices
                } catch (_: SecurityException) {
                    emptyList()
                }
                adapter.closeProfileProxy(profile, proxy)
                if (answer.isActive) answer.resume(devices)
            }

            override fun onServiceDisconnected(profile: Int) = Unit
        }
        val asked = try {
            adapter.getProfileProxy(context, listener, profile)
        } catch (_: SecurityException) {
            false
        } catch (_: IllegalArgumentException) {
            false
        }
        if (!asked && answer.isActive) answer.resume(emptyList())
    }

    private fun profiles(): List<Int> = buildList {
        add(BluetoothProfile.HEADSET)
        add(BluetoothProfile.A2DP)
        add(BluetoothProfile.HEARING_AID)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) add(BluetoothProfile.LE_AUDIO)
    }

    private companion object {
        val ANSWER_LIMIT = 2.seconds
    }
}
