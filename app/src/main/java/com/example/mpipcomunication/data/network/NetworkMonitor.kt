package com.example.mpipcomunication.data.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged

/**
 * Ја следи вистинската интернет врска на телефонот.
 * Апликацијата не проверува постојано: Android сам ја известува штом врската ќе се смени.
 */
class NetworkMonitor(context: Context) {

    private val connectivityManager =
        context.applicationContext.getSystemService(ConnectivityManager::class.java)

    /** Дали има интернет токму сега. */
    fun isOnlineNow(): Boolean =
        connectivityManager.getNetworkCapabilities(connectivityManager.activeNetwork).hasInternet()

    /** true кога има интернет, false кога нема. Нова вредност стигнува при секоја промена. */
    val isOnline: Flow<Boolean> = callbackFlow {
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onCapabilitiesChanged(network: Network, capabilities: NetworkCapabilities) {
                trySend(capabilities.hasInternet())
            }

            override fun onLost(network: Network) {
                trySend(false)
            }
        }
        connectivityManager.registerDefaultNetworkCallback(callback)
        // Ако веќе нема мрежа, Android не јавува ништо, па почетната состојба ја читаме сами.
        trySend(isOnlineNow())
        awaitClose { connectivityManager.unregisterNetworkCallback(callback) }
    }.conflate().distinctUntilChanged()
}

/**
 * VALIDATED значи дека Android проверил дека интернетот навистина работи.
 * Само поврзан Wi-Fi не е доволно, бидејќи рутерот може да е без интернет.
 */
private fun NetworkCapabilities?.hasInternet(): Boolean =
    this != null &&
        hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
        hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
